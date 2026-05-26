## 2025-02-14 - Fix hardcoded JWT secret and information leakage in Spring Boot configuration
**Vulnerability:** Hardcoded JWT secret used across all environments, and `server.error.include-message` / `server.error.include-binding-errors` enabled which exposes detailed exception traces to clients.
**Learning:** Spring Boot configurations should use environment variable interpolation (e.g. `${JWT_SECRET:fallback}`) for sensitive tokens, even when falling back to a dummy string for local development. Verbose error messaging (like `include-message`) leaks internal architectural details and should always be disabled (`never`) by default.
**Prevention:** Always use `${VAR_NAME:fallback}` for secrets in `application.yaml` and explicitly set `server.error.include-message: never`.
