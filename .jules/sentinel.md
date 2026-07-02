## 2024-05-18 - Prevented Hardcoded Credentials and Information Leakage
**Vulnerability:** Several sensitive items were hardcoded or improperly configured:
1. Hardcoded DB passwords and Grafana admin passwords in `docker-compose.yml`.
2. Hardcoded DB password in `application.yaml` and `music_consumer.py`.
3. Hardcoded JWT secret in `application.yaml`.
4. Spring Boot error configuration (`server.error.include-message` and `server.error.include-binding-errors`) was set to `always`, which leaks internal exceptions or stack traces to clients.
**Learning:** Hardcoding credentials in config files creates significant security risks if pushed to public or even private repositories. Also, exposing internal error details allows attackers to map out the application's internal structure and discover new vulnerabilities. The backend was configured to leak error messages and stack traces to clients.
**Prevention:**
1. Always use environment variables for passwords and secrets in `docker-compose.yml`, `application.yaml`, and Python scripts. Provide secure fallbacks for local dev (e.g., `${DB_PASSWORD:-localdev}`).
2. In Spring Boot, ensure `server.error.include-message` and `server.error.include-binding-errors` are strictly set to `never` to prevent information leakage.
