import logging
import grpc
from generated import vibe_services_pb2
from generated import vibe_services_pb2_grpc
from core.vectorizer import build_vector
from core.similarity import cosine_similarity_score, batch_cosine_similarity

logger = logging.getLogger(__name__)

class MusicServicer(vibe_services_pb2_grpc.MusicServiceServicer):
    
    def Vectorize(self, request, context):
        try:
            logger.info(f"Vectorize called with {len(request.artist_names)} artists")
            vector = build_vector(list(request.artist_names), list(request.play_weights))
            return vibe_services_pb2.FloatVector(values=vector.tolist())
        except Exception as e:
            logger.error(f"Error in Vectorize: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            return vibe_services_pb2.FloatVector()

    def Score(self, request, context):
        try:
            score = cosine_similarity_score(list(request.vector_a.values), list(request.vector_b.values))
            return vibe_services_pb2.ScoreResponse(similarity_score=score)
        except Exception as e:
            logger.error(f"Error in Score: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            return vibe_services_pb2.ScoreResponse()

    def BatchScore(self, request, context):
        try:
            other_vecs = [list(v.values) for v in request.other_vectors]
            scores = batch_cosine_similarity(list(request.base_vector.values), other_vecs)
            return vibe_services_pb2.BatchScoreResponse(scores=scores)
        except Exception as e:
            logger.error(f"Error in BatchScore: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            return vibe_services_pb2.BatchScoreResponse()
