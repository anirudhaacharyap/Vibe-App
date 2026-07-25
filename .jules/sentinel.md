## 2024-07-26 - Critical Secrets Configuration
**Vulnerability:** Several hardcoded secrets were identified within `application.yaml` (JWT secret, Dev-Mode true, error trace exposure) and `docker-compose.yml` (POSTGRES password, Grafana password).
**Learning:** These configuration files lacked proper usage of environment variables with fallbacks, leading to potential exposure in production. Spring Boot error settings were also misconfigured to show verbose messages.
**Prevention:** Always use environment variable substitution like `${JWT_SECRET:fallback}` in config files for credentials, and securely configure defaults like `server.error.include-message: never`.
