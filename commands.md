# Vibe App — Command Reference

All commands you need to run the full Vibe App stack. Run everything from the project root: `c:\Vibe App\vibe-app`

---

## 🐳 Docker Compose (Infrastructure)

```powershell
# Start ALL services (Postgres, Redis, Kafka, Nginx, Prometheus, Grafana, Loki, Promtail)
docker compose up -d

# Check status of all containers
docker compose ps

# View logs for a specific service
docker compose logs -f postgres       # Follow Postgres logs
docker compose logs -f kafka          # Follow Kafka logs
docker compose logs -f prometheus     # Follow Prometheus logs
docker compose logs -f grafana        # Follow Grafana logs

# Stop all services (keeps data in volumes)
docker compose down

# Stop all services AND delete all data (nuclear option)
docker compose down -v

# Restart a single service
docker compose restart redis
docker compose restart kafka

# Rebuild after changing a Dockerfile
docker compose up -d --build
```

---

## 🤖 ML Service (FastAPI + gRPC)

```powershell
# Build the ML service Docker image
docker build -t vibe-ml-service ./ml-service

# Run the ML service container
docker run -d --name vibe-ml `
  -p 8001:8001 `
  -p 8002:8002 `
  -p 50051:50051 `
  vibe-ml-service

# Stop the ML service
docker stop vibe-ml

# Remove the ML service container (so you can re-run)
docker rm vibe-ml

# Rebuild + restart in one go
docker stop vibe-ml; docker rm vibe-ml; docker build -t vibe-ml-service ./ml-service; docker run -d --name vibe-ml -p 8001:8001 -p 8002:8002 -p 50051:50051 vibe-ml-service

# Check ML service health
curl http://localhost:8001/health

# Check ML service Prometheus metrics
curl http://localhost:8001/metrics       # HTTP metrics
curl http://localhost:8002               # gRPC + custom metrics
```

---

## ☕ Spring Boot Backend

```powershell
# Run from the Backend directory
cd Backend/backend

# Build the project
./gradlew build

# Run the backend (starts on port 8090)
./gradlew bootRun

# Run with Spotify env vars
$env:SPOTIFY_CLIENT_ID="your-client-id"
$env:SPOTIFY_CLIENT_SECRET="your-client-secret"
./gradlew bootRun

# Check health
curl http://localhost:8090/health

# Check Prometheus metrics endpoint
curl http://localhost:8090/actuator/prometheus

# Check all actuator endpoints
curl http://localhost:8090/actuator
```

---

## 📱 Flutter Frontend

```powershell
# Navigate to frontend
cd Frontend/vibe_app_frontend

# Get dependencies
flutter pub get

# Analyze code (should show 0 issues)
flutter analyze

# Run on physical device (USB)
flutter run

# Clean build cache (if constants seem stale)
flutter clean
flutter pub get
flutter run

# Build debug APK
flutter build apk --debug
```

---

## 🔌 ADB (Physical Device)

```powershell
# Set up USB bridge (run EVERY TIME you reconnect the cable)
& "C:\Users\aniru\AppData\Local\Android\Sdk\platform-tools\adb.exe" reverse tcp:8090 tcp:8090

# Verify bridge is active
& "C:\Users\aniru\AppData\Local\Android\Sdk\platform-tools\adb.exe" reverse --list

# List connected devices
& "C:\Users\aniru\AppData\Local\Android\Sdk\platform-tools\adb.exe" devices

# Remove all reverse mappings
& "C:\Users\aniru\AppData\Local\Android\Sdk\platform-tools\adb.exe" reverse --remove-all
```

---

## 📊 Monitoring & Observability

| Service | URL | Credentials |
|---|---|---|
| **Grafana** | http://localhost:3000 | `admin / vibeadmin` |
| **Prometheus** | http://localhost:9090 | No auth |
| **Loki** | http://localhost:3100 | No auth |
| **GraphiQL** | http://localhost:8090/graphiql | No auth |

```powershell
# Check Prometheus targets (all should show UP)
# Open: http://localhost:9090/targets

# Quick Prometheus queries to test:
# Open http://localhost:9090 and paste:
#   vibe_gps_pings_received_total
#   http_server_requests_seconds_count
#   jvm_memory_used_bytes{area="heap"}

# Search logs in Grafana:
# Open http://localhost:3000 → Explore → Loki
# Query: {container=~".*vibeapp.*"}
```

---

## 🧹 Cleanup Commands

```powershell
# Stop ALL running Docker containers (not just compose)
docker stop $(docker ps -q)

# Remove all stopped containers
docker container prune

# Remove unused images (saves disk space)
docker image prune

# Remove unused volumes (⚠️ DELETES DATA)
docker volume prune

# Full cleanup — everything
docker system prune -a --volumes
```

---

## 🔥 Quick Start (Full Stack)

Run these in order to start everything from scratch:

```powershell
# 1. Start infrastructure
cd "c:\Vibe App\vibe-app"
docker compose up -d

# 2. Start ML service
docker build -t vibe-ml-service ./ml-service
docker run -d --name vibe-ml -p 8001:8001 -p 8002:8002 -p 50051:50051 vibe-ml-service

# 3. Start Spring Boot backend (new terminal)
cd "c:\Vibe App\vibe-app\Backend\backend"
./gradlew bootRun

# 4. Connect phone + run Flutter app (new terminal)
cd "c:\Vibe App\vibe-app\Frontend\vibe_app_frontend"
& "C:\Users\aniru\AppData\Local\Android\Sdk\platform-tools\adb.exe" reverse tcp:8090 tcp:8090
flutter run
```

---

## ⚠️ Common Fixes

| Problem | Fix |
|---|---|
| `Connection refused` on phone | Run `adb reverse tcp:8090 tcp:8090` — USB bridge broken |
| Docker command fails | Start Docker Desktop first, wait 30s |
| Stale Flutter constants | `flutter clean && flutter pub get && flutter run` |
| Port 8080 blocked by Oracle | Ignore — backend uses port 8090 |
| Grafana shows "No data" | Check `http://localhost:9090/targets` — targets must be UP |
| Kafka won't start | Check `CLUSTER_ID` is a valid base64 UUID |
