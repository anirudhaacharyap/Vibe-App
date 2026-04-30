import logging
import grpc
from generated import vibe_services_pb2
from generated import vibe_services_pb2_grpc
from core.clustering import detect_event_cluster
from core.metrics import (
    detect_cluster_calls, detect_cluster_duration,
    detect_cluster_events_found,
)

logger = logging.getLogger(__name__)

class EventServicer(vibe_services_pb2_grpc.EventServiceServicer):
    
    def DetectCluster(self, request, context):
        detect_cluster_calls.inc()
        with detect_cluster_duration.time():
            try:
                coords = [(p.lat, p.lng) for p in request.coords]
                logger.info(f"DetectCluster called with {len(coords)} coordinates")
                
                result = detect_event_cluster(coords)
                
                # Track how many times DBSCAN actually finds an event
                if result.get("is_event", False):
                    detect_cluster_events_found.inc()
                
                return vibe_services_pb2.DetectClusterResponse(
                    is_event=result.get("is_event", False),
                    center_lat=result.get("center_lat", 0.0),
                    center_lng=result.get("center_lng", 0.0),
                    user_count=result.get("user_count", 0)
                )
            except Exception as e:
                logger.error(f"Error in DetectCluster: {e}")
                return vibe_services_pb2.DetectClusterResponse(is_event=False)
