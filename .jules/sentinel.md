## 2024-05-24 - Information Leakage & Hardcoded JWT Secret
**Vulnerability:**
1. `server.error.include-message: always` and `server.error.include-binding-errors: always` in `application.yaml` caused Spring Boot to expose internal application stack traces and binding error details to users in API responses.
2. The JWT secret `app.jwt.secret` was hardcoded directly in `application.yaml`, which could lead to compromised authentication in production if the codebase is exposed.
**Learning:**
1. While Spring Boot defaults to hiding error details, developers often enable them during development and forget to disable them, leading to information leakage in production.
2. Hardcoded secrets are a common risk; Spring's `${ENV_VAR:fallback}` syntax is essential to provide defaults for local dev while allowing secure injection in production.
**Prevention:**
1. Always ensure `server.error.include-message` and `server.error.include-binding-errors` are set to `never` in production configurations, relying on server-side logging instead.
2. Never hardcode sensitive secrets in configuration files; always use environment variables with secure defaults for local environments.
