import numpy as np
from sklearn.cluster import DBSCAN

def detect_event_cluster(coords: list[tuple[float, float]], min_users: int = 15, radius_degrees: float = 0.0005) -> dict:
    """
    DBSCAN clustering to detect localized event hotspots over geographic projections.
    
    eps=0.0005: Earth's maximum neighborhood radius (approx ~50 meters).
    haversine metric: Properly handles Earth's spherical curvature to avoid flat map distortions.
    """
    # 1. Base threshold
    if len(coords) < min_users:
        return {"is_event": False}

    # 2. Convert coordinates to numpy and project into radians for haversine
    X = np.radians(np.array(coords))

    # 3. Feed the Radian projection into DBSCAN
    db = DBSCAN(
        eps=radius_degrees,
        min_samples=min_users,
        algorithm='ball_tree', # Required optimization structure for Haversine
        metric='haversine'
    ).fit(X)

    # 4. Extract generated labels
    labels = db.labels_
    unique_labels = set(labels) - {-1} # -1 indicates loose 'noise' anomalies

    # 5. Check if any valid clusters were instantiated
    if not unique_labels:
        return {"is_event": False}

    # 6. Extract the most populous cluster label
    largest = max(unique_labels, key=lambda l: (labels == l).sum())

    # 7. Reverse-lookup coordinates matching the largest cluster
    cluster_coords = np.array(coords)[labels == largest]

    # 8. Unify into a geographic center point (centroid)
    center = cluster_coords.mean(axis=0)

    # 9. Send payload
    return {
        "is_event": True,
        "center_lat": float(center[0]),
        "center_lng": float(center[1]),
        "user_count": int((labels == largest).sum())
    }
