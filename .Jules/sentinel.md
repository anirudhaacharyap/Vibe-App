## 2025-03-08 - Replace hardcoded secrets with environment variables
**Vulnerability:** Hardcoded credentials (`POSTGRES_PASSWORD`, `GF_SECURITY_ADMIN_PASSWORD`, `app.jwt.secret`) were present in `application.yaml`, `docker-compose.yml`, and `music_consumer.py`. This poses a risk of secret exposure if the code is committed to a public repository.
**Learning:** Configurations often use hardcoded fallback values for local development, which can be mistakenly committed or deployed.
**Prevention:** Use environment variables with default fallback values (e.g., `${DB_PASSWORD:localdev}`) to allow local development to continue seamlessly while permitting secure injection of production secrets via environment variables.
