## 2024-05-23 - Hardcoded Secrets in Configuration Files
**Vulnerability:** Hardcoded secrets (database passwords, JWT secrets, admin passwords) were found in `docker-compose.yml`, `application.yaml`, and Python source code. Also, Spring Boot was configured to leak error messages to the client (`include-message: always`).
**Learning:** Development configurations often leak into production if secrets aren't parameterized from the start. Hardcoded secrets in source control are a critical risk.
**Prevention:** Always use environment variables with sensible defaults for local development (e.g., `${DB_PASSWORD:-localdev}`). Configure production servers to not leak exception details.
