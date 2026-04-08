# Vibe App — Social Discovery Backend

Vibe App is a high-performance social discovery platform built with a modern distributed architecture. It leverages Spring Boot for the core business logic, Python for Machine Learning processing, and a suite of high-performance data tools (PostgreSQL/PostGIS, Redis, Kafka).

## 🚀 Recent Updates

### 1. GraphQL Profile Aggregator (Latest)
- **Unified API**: Replaced multiple REST calls with a single GraphQL endpoint (`/graphql`).
- **Data Aggregation**: Merges data from Users, Music Profiles, Matches, and Encounters into a single queryable schema.
- **Client Flexibility**: Allows the Flutter mobile app to request only the specific fields needed for the profile view, reducing network overhead.
- **Tools**: Enabled **GraphiQL IDE** at `/graphiql` for schema exploration.

### 2. Machine Learning Microservice (gRPC)
- **FastAPI / Python**: A dedicated ML service for scientific computing (`NumPy`, `scikit-learn`).
- **gRPC Communication**: Utilizes high-performance binary protocols (HTTP/2) for Spring Boot ↔ Python communication.
- **Vectorization**: Transforms user music tastes into 100-dimensional mathematical vectors.
- **DBSCAN Clustering**: Monitors geographic coordinates to detect real-world "Event" hotspots in real-time.

### 3. Core Features
- **JWT Authentication**: Stateless security for all API endpoints.
- **GPS Kafka Pipeline**: Efficiently processes massive streams of location pings via Kafka to detect crossed paths.
- **Proximity Feed**: A specialized Discovery Feed using PostGIS for geographic proximity and ML scores for music compatibility.
- **Encounters & Match Detection**: Automatic detection of geographic encounters and swipe-based matching.

## 🛠️ Technology Stack
- **Languages**: Java 21, Python 3.11+
- **Frameworks**: Spring Boot 3.x, FastAPI
- **Database**: PostgreSQL + PostGIS (Geospatial) + pgvector
- **Cache**: Redis (Redisson)
- **Messaging**: Apache Kafka
- **API**: GraphQL, REST, gRPC

## 🚦 Getting Started

### 1. Infrastructure
Spin up the core databases and message brokers:
```bash
docker compose up -d
```

### 2. ML Service (Python)
Build and run the ML microservice:
```bash
cd ml-service
docker build -t vibe-ml-service .
docker run -p 8001:8001 -p 50051:50051 vibe-ml-service
```

### 3. Backend (Java)
Run the Spring Boot application from IntelliJ or via Gradle:
```bash
./gradlew bootRun
```

## 🧪 Testing the Bridge
You can verify the Java ↔ Python gRPC connection by hitting:
`GET http://localhost:8090/api/test/grpc-score`
*(Requires a valid JWT token in the Authorization header)*
