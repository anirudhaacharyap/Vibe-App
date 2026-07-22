## 2025-05-24 - Hardcoded Credentials in Configuration Files
**Vulnerability:** Hardcoded database passwords, Grafana admin passwords, and JWT secrets were found in `docker-compose.yml`, `application.yaml`, and `music_consumer.py`. Additionally, verbose error messages were enabled in production configuration.
**Learning:** Hardcoding secrets exposes sensitive data in version control and makes credential rotation difficult. Fallback values in environments strings should be used.
**Prevention:** Use environment variables with fallbacks (e.g., `${DB_PASSWORD:-localdev}`) for all secrets, and ensure `server.error.include-message` is set to `never` in Spring Boot configurations to prevent information leakage.
