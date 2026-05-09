## 2024-05-09 - Hardcoded secrets in config and codebase
**Vulnerability:** Hardcoded JWT secret string in `Backend/backend/src/main/resources/application.yaml` and hardcoded plain-text database credentials in `ml-service/kafka/music_consumer.py`.
**Learning:** Services in this repository historically defaulted to hardcoding local dev credentials directly into configuration templates and python scripts rather than relying on environment variables or dotenv files.
**Prevention:** Always use environment variable substitution with safe local fallbacks (e.g., `${JWT_SECRET:default}` in Spring Boot and `os.environ.get("DB_USER", "default")` in Python) when defining connection strings or keys.
