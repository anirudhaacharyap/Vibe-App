## 2024-05-24 - Remove Hardcoded JWT Secret and Prevent Information Leakage
**Vulnerability:** Hardcoded JWT secret in `application.yaml` and information leakage via verbose server errors and plain string controller responses.
**Learning:** Spring Boot defaults and dev-focused configs often leak sensitive internals (like stack traces or generic bad request details). Using raw `e.getMessage()` can leak internals or, if wrapped improperly in `Map.of()`, cause a NullPointerException.
**Prevention:** Always use environment variables for secrets with safe dev fallbacks (e.g., `${JWT_SECRET:fallback}`). Disable `server.error.include-message` in production configs and wrap API error responses in structured, null-safe JSON.
