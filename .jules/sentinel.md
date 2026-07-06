## 2024-05-24 - Prevent Information Leakage and Hardcoded Credentials
**Vulnerability:** The application was exposing full error messages via HTTP and had hardcoded DB credentials in config.
**Learning:** Hardcoding credentials and leaving Spring Boot error verbosity enabled in production configs makes the application an easy target for attackers gathering info and compromising local development/test stages.
**Prevention:** Use environment variables with fallbacks (e.g., `${DB_PASSWORD:localdev}`) for secrets and set `server.error.include-message` to `never`.
