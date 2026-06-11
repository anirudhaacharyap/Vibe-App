## 2025-02-15 - Hardcoded Credentials and Info Leakage in Config Files
**Vulnerability:** Hardcoded database and JWT secrets found in `application.yaml`, `docker-compose.yml`, and `ml-service/kafka/music_consumer.py`. In addition, error responses in `application.yaml` were configured to expose detailed stack traces or exceptions to clients.
**Learning:** Hardcoded credentials can lead to severe data breaches if source code is exposed. Exposing error details in a production environment gives attackers valuable information about internal server workings.
**Prevention:** Always use environment variable fallbacks (e.g., `${DB_PASSWORD:localdev}`) for secrets in config files. Configure Spring Boot to suppress error details in HTTP responses (`server.error.include-message: never`).
