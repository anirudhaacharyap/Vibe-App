import logging

logger = logging.getLogger(__name__)

def start_music_consumer():
    """
    Kafka background worker that continuously listens for music synchronization
    events off the `music-refresh` stream.
    """
    logger.info("Music Kafka consumer starting...")
    logger.info("Consumer stub — full implementation in Spotify OAuth step")
    # Non-blocking return allows asyncio to continue execution 
    return
