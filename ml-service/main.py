import asyncio
import logging
import grpc
from concurrent import futures
from fastapi import FastAPI
import uvicorn
from generated import vibe_services_pb2_grpc
from servicers.music_servicer import MusicServicer
from servicers.event_servicer import EventServicer

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="Vibe ML Service")

@app.get("/health")
def health():
    return {"status": "ok", "service": "vibe-ml"}

@app.get("/test/vectorize")
def test_vectorize():
    from core.vectorizer import build_vector
    vector = build_vector(
        ["Harry Styles", "Taylor Swift", "The Weeknd"],
        [0.5, 0.3, 0.2]
    )
    return {"vector_length": len(vector), "sample": vector[:5].tolist()}

@app.get("/test/similarity")
def test_similarity():
    from core.vectorizer import build_vector
    from core.similarity import cosine_similarity_score
    vec_a = build_vector(["Harry Styles", "Taylor Swift"], [0.7, 0.3])
    vec_b = build_vector(["Harry Styles", "Ed Sheeran"], [0.6, 0.4])
    score = cosine_similarity_score(vec_a.tolist(), vec_b.tolist())
    return {"similarity_score": score}

@app.get("/test/cluster")
def test_cluster():
    from core.clustering import detect_event_cluster
    coords = [(12.9352 + i*0.0001, 77.6245 + i*0.0001) for i in range(20)]
    result = detect_event_cluster(coords, min_users=10)
    return result

def start_grpc_server():
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    vibe_services_pb2_grpc.add_MusicServiceServicer_to_server(MusicServicer(), server)
    vibe_services_pb2_grpc.add_EventServiceServicer_to_server(EventServicer(), server)
    server.add_insecure_port("[::]:50051")
    server.start()
    logger.info("gRPC server started on port 50051")
    return server

if __name__ == "__main__":
    grpc_server = start_grpc_server()

    # Start Kafka consumer in background thread
    from kafka.music_consumer import start_music_consumer
    start_music_consumer()

    logger.info("FastAPI HTTP server starting on port 8001")
    uvicorn.run(app, host="0.0.0.0", port=8001)
