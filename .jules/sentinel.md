## 2024-05-15 - Fix Information Leakage and Hardcoded Secret
**Vulnerability:** `server.error.include-message` and `server.error.include-binding-errors` were set to `always`, exposing internal exceptions. `app.jwt.secret` was hardcoded in `application.yaml`.
**Learning:** Spring Boot's default or development configurations (like returning verbose error messages) and hardcoded secrets can easily leak into production if `application.yaml` is not secured.
**Prevention:** Always set `server.error.include-message` and `server.error.include-binding-errors` to `never`. Inject sensitive credentials like JWT secrets via environment variables (e.g., `${JWT_SECRET:fallback}`).
