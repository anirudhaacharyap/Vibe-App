## 2024-05-24 - Prevent Hardcoded Credentials in docker-compose.yml
**Vulnerability:** Hardcoded credentials (`GF_SECURITY_ADMIN_PASSWORD` and `POSTGRES_PASSWORD`) in `docker-compose.yml` expose sensitive passwords.
**Learning:** Default configurations in infrastructure code can leak credentials. Using environment variables with fallbacks allows secure deployments while keeping local development seamless.
**Prevention:** Always use environment variable substitution with sensible, non-production fallbacks (e.g., `${DB_PASSWORD:-localdev}`) in Docker Compose files for any credential or secret.
