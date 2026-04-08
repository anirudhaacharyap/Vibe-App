import numpy as np
from sklearn.metrics.pairwise import cosine_similarity

def cosine_similarity_score(vector_a: list[float], vector_b: list[float]) -> float:
    """
    Computes angle projection similarity between two raw vectors safely.
    """
    base = np.array(vector_a).reshape(1, -1)
    compare = np.array(vector_b).reshape(1, -1)
    
    score = cosine_similarity(base, compare)[0][0]
    
    # Clamp to [0.0, 1.0] avoiding precision artifacts
    return float(max(0.0, min(1.0, score)))

def batch_cosine_similarity(base_vector: list[float], other_vectors: list[list[float]]) -> list[float]:
    """
    Computes one-to-many similarities using highly-optimized numpy broadcasting.
    This resolves the N+1 API call bottleneck.
    """
    if not other_vectors:
        return []

    base = np.array(base_vector).reshape(1, -1)
    others = np.array(other_vectors)
    
    # Passing the whole block to sklearn processes all distances natively in optimized C code
    scores = cosine_similarity(base, others)[0]
    
    return [float(max(0.0, min(1.0, s))) for s in scores]
