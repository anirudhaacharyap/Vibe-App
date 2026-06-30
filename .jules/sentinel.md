## 2024-06-30 - Fix hardcoded secrets
**Vulnerability:** Hardcoded database and JWT secrets found in docker-compose.yml, application.yaml, and python code.
**Learning:** Hardcoding secrets exposes them in version control. Using environment variables with fallbacks allows for secure production deployments while keeping local development frictionless.
**Prevention:** Always use environment variables for sensitive configuration values.
