## 2024-05-20 - Removed Hardcoded Secrets from Configuration
**Vulnerability:** Hardcoded credentials (DB password, JWT secret, Grafana admin password) were present in `application.yaml` and `docker-compose.yml`, risking exposure if the repository is public or compromised.
**Learning:** Spring Boot YAML files use `${VAR:default}` syntax for environment variable fallbacks, while Docker Compose uses `${VAR:-default}`. These fallbacks allow externalizing secrets without breaking the local development experience.
**Prevention:** Always use environment variables with fallbacks in configuration files for sensitive data rather than committing plain text secrets to version control.
