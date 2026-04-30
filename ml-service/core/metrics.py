"""
Custom Prometheus Metrics for the Vibe ML Service.

These metrics track gRPC call counts and durations for the
three core ML operations: Vectorize, Score/BatchScore, and
DetectCluster. They are exposed on a separate HTTP port (8002)
so Prometheus can scrape them independently of FastAPI.

HOW PROMETHEUS METRICS WORK IN PYTHON:
  Counter — increments by 1 on each call (never decreases)
  Histogram — measures duration buckets (automatically computes
              avg, p50, p95, p99 from the bucket distribution)

  Prometheus scrapes these values every 15 seconds and stores
  the time-series. Grafana queries the time-series to build
  charts like "gRPC calls per minute" or "p95 latency".
"""

from prometheus_client import Counter, Histogram

# ─── gRPC Vectorize Metrics ──────────────────────────────────
vectorize_calls = Counter(
    'vibe_grpc_vectorize_total',
    'Total Vectorize gRPC calls received')

vectorize_duration = Histogram(
    'vibe_grpc_vectorize_duration_seconds',
    'Vectorize gRPC call duration in seconds')

# ─── gRPC Score Metrics ──────────────────────────────────────
score_calls = Counter(
    'vibe_grpc_score_total',
    'Total Score gRPC calls received')

score_duration = Histogram(
    'vibe_grpc_score_duration_seconds',
    'Score gRPC call duration in seconds')

# ─── gRPC BatchScore Metrics ─────────────────────────────────
batch_score_calls = Counter(
    'vibe_grpc_batch_score_total',
    'Total BatchScore gRPC calls received')

batch_score_duration = Histogram(
    'vibe_grpc_batch_score_duration_seconds',
    'BatchScore gRPC call duration in seconds')

# ─── gRPC DetectCluster Metrics ──────────────────────────────
detect_cluster_calls = Counter(
    'vibe_grpc_detect_cluster_total',
    'Total DetectCluster gRPC calls received')

detect_cluster_duration = Histogram(
    'vibe_grpc_detect_cluster_duration_seconds',
    'DetectCluster gRPC call duration in seconds')

detect_cluster_events_found = Counter(
    'vibe_event_clusters_found_total',
    'Total event clusters detected by DBSCAN')
