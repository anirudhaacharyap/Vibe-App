## 2024-05-27 - Information Leakage and Hardcoded Secrets in application.yaml
**Vulnerability:** The Spring Boot backend's `application.yaml` contained hardcoded credentials (`app.jwt.secret`, `password`) and was configured to expose internal error messages and binding errors (`server.error.include-message: always`, `server.error.include-binding-errors: always`).
**Learning:** Configurations meant for local development were left in the primary configuration file, leading to potential data exposure in production environments.
**Prevention:** Always use environment variables with fallbacks (e.g., `${ENV_VAR:fallback_value}`) for secrets in configuration files. Set `server.error` properties to `never` to prevent stack trace/internal message exposure.
