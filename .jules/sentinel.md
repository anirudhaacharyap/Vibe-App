## 2024-07-03 - Hardcoded Credentials in Configuration
**Vulnerability:** Found hardcoded database and application secrets in docker-compose.yml, application.yaml, and Python kafka consumer.
**Learning:** Hardcoded credentials across multiple services make rotation difficult and expose sensitive data if code is compromised. The fallback syntax (e.g. `${DB_PASSWORD:-localdev}`) allows for secure overrides in production while maintaining developer velocity.
**Prevention:** Always use environment variables with sensible defaults for local development. Never hardcode passwords or secrets directly in code or configuration files.
