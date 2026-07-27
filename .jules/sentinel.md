## 2024-07-27 - Remove Hardcoded Credentials
**Vulnerability:** Hardcoded database and Grafana passwords in `docker-compose.yml` and `application.yaml` (`POSTGRES_PASSWORD`, `GF_SECURITY_ADMIN_PASSWORD`, `password`, `secret`).
**Learning:** Config files often leave default passwords hardcoded for local development, which could be accidentally checked into version control and exposed. Even JWT secrets are hardcoded sometimes.
**Prevention:** Always use environment variable interpolation with default fallbacks (e.g. `${DB_PASSWORD:-localdev}` in docker-compose or `${DB_PASSWORD:localdev}` in Spring YAML) so that production environments can inject secrets without modifying tracked code, while keeping local dev functional.
