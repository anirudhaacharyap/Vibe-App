import numpy as np

def build_vector(artist_names: list[str], play_weights: list[float], vector_size: int = 100) -> np.ndarray:
    """
    Converts a user's listening history into a mathematical float vector.
    """
    # 1. If artist_names is empty, return zero vector
    if not artist_names:
        return np.zeros(vector_size, dtype=float)

    # 3. Create a zero vector of size vector_size
    vector = np.zeros(vector_size, dtype=float)

    # 4. For each (artist, weight) pair map into the array
    for artist, weight in zip(artist_names, play_weights):
        # 2. Deterministic mapping: string hash modulo pushes it into bounded dimension indices
        index = hash(artist.lower()) % vector_size
        vector[index] += weight

    # 5. Normalize the vector to unit length (L2 norm)
    #    This is critical because we only care about the *angle* (taste direction), 
    #    not the magnitude (total streams), preventing super-users from dominating matching.
    norm = np.linalg.norm(vector)
    if norm > 0:
        vector = vector / norm

    # 6. Return the normalized vector
    return vector
