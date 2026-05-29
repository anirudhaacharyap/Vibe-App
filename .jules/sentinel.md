## 2024-05-24 - Fix Hardcoded JWT Secret & Stack Trace Leakage
**Vulnerability:** Spring Boot exposed stack traces/internal error messages on REST endpoints via `include-message: always`. JWT secrets were hardcoded directly in `application.yaml` instead of using environment variables.
**Learning:** Always disable verbose error details in Spring Boot configurations (`server.error.include-message=never`) for production environments to avoid information disclosure. Always provide a fallback via environment variables (e.g., `${JWT_SECRET:fallback}`) to manage secrets securely.
**Prevention:** Use Spring property fallbacks for all secrets and maintain strict restrictions on auto-configured error detail properties.
