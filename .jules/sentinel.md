## 2025-02-27 - Hardcoded JWT Secret and Information Leakage
**Vulnerability:** Hardcoded JWT secret in `application.yaml` and server error settings exposing full exception details.
**Learning:** Hardcoding credentials exposes sensitive keys to version control. Enabling `include-message` and `include-binding-errors` causes Spring Boot to leak internal implementation details via error responses, aiding attackers in reconnaissance.
**Prevention:** Always use environment variable fallback syntax (e.g. `${JWT_SECRET:fallback}`) for secrets in configuration files and set `server.error.include-message` and `server.error.include-binding-errors` to `never` in production configurations.
