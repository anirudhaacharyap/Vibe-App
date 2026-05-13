import logging
import json
import threading
import psycopg2
import grpc
import os
from generated import vibe_services_pb2
from generated import vibe_services_pb2_grpc

logger = logging.getLogger(__name__)

# Database connection parameters
DB_CONFIG = {
    "host": os.environ.get("DB_HOST", "host.docker.internal"),
    "port": int(os.environ.get("DB_PORT", 5433)),
    "database": os.environ.get("DB_NAME", "vibeapp"),
    "user": os.environ.get("DB_USER", "vibe"),
    # Note: "localdev" is safe as a fallback strictly for local development
    "password": os.environ.get("DB_PASSWORD", "localdev")
}

KAFKA_BOOTSTRAP = os.environ.get("KAFKA_BOOTSTRAP_SERVERS", "host.docker.internal:9092")


def _consume_loop():
    """
    Blocking consumer loop that runs in a background thread.

    For each 'music-refresh' message:
      1. Parse userId from message value
      2. Fetch topArtistsJson from PostgreSQL
      3. Build play weights based on artist rank position
      4. Call Vectorize via local gRPC to generate a 100-dim vector
      5. Store the vector back in PostgreSQL as a JSON string
    """
    from confluent_kafka import Consumer, KafkaError

    conf = {
        "bootstrap.servers": KAFKA_BOOTSTRAP,
        "group.id": "music-vectorizer",
        "auto.offset.reset": "earliest"
    }

    consumer = Consumer(conf)
    consumer.subscribe(["music-refresh"])
    logger.info("Kafka consumer subscribed to 'music-refresh' topic")

    while True:
        msg = consumer.poll(1.0)
        if msg is None:
            continue
        if msg.error():
            if msg.error().code() == KafkaError._PARTITION_EOF:
                continue
            logger.error(f"Kafka error: {msg.error()}")
            continue

        try:
            user_id = msg.value().decode("utf-8")
            logger.info(f"Music Kafka consumer received message for user {user_id}")
            _vectorize_user(user_id)
        except Exception as e:
            logger.error(f"Error processing music-refresh message: {e}")


def _vectorize_user(user_id: str):
    """
    Fetches artist data from PostgreSQL, vectorizes via gRPC, stores vector back.
    """
    conn = None
    try:
        conn = psycopg2.connect(**DB_CONFIG)
        cur = conn.cursor()

        # Fetch the artist names JSON from music_profiles
        cur.execute(
            "SELECT top_artists_json FROM music_profiles WHERE user_id = %s",
            (user_id,)
        )
        row = cur.fetchone()
        if row is None or row[0] is None:
            logger.warn(f"No music profile or artists found for user {user_id}")
            return

        artists = json.loads(row[0])
        if not artists:
            logger.warn(f"Empty artist list for user {user_id}")
            return

        # Build play weights based on position ranking
        # Artist #1 gets highest weight, last artist gets lowest
        num_artists = len(artists)
        weights = [(num_artists - i) / num_artists for i in range(num_artists)]

        # Call Vectorize via local gRPC (same container, port 50051)
        channel = grpc.insecure_channel("localhost:50051")
        stub = vibe_services_pb2_grpc.MusicServiceStub(channel)

        request = vibe_services_pb2.VectorizeRequest(
            artist_names=artists,
            play_weights=weights
        )
        response = stub.Vectorize(request)
        vector = list(response.values)

        # Store vector back in PostgreSQL as JSON string
        vector_json = json.dumps(vector)
        cur.execute(
            "UPDATE music_profiles SET music_vector_json = %s, last_synced = NOW() WHERE user_id = %s",
            (vector_json, user_id)
        )
        conn.commit()

        logger.info(f"Vectorized music profile for user {user_id} ({len(artists)} artists → {len(vector)}-dim vector)")

    except Exception as e:
        logger.error(f"Failed to vectorize user {user_id}: {e}")
        if conn:
            conn.rollback()
    finally:
        if conn:
            conn.close()


def start_music_consumer():
    """
    Starts the Kafka consumer in a background daemon thread.
    The thread runs forever, polling for new messages.
    """
    thread = threading.Thread(target=_consume_loop, daemon=True)
    thread.start()
    logger.info("Music Kafka consumer thread started")
