## 2024-05-18 - Fix information leakage in error responses
**Vulnerability:** Spring Boot was configured to always include exception messages and binding errors in HTTP responses, and a development debug endpoint (`/api/dev/*`) was enabled by default.
**Learning:** Exposing full error details can leak sensitive internal logic or state to attackers, while active development endpoints present a risk of unauthorized actions in production environments.
**Prevention:** Always configure `server.error.include-message: never` and `server.error.include-binding-errors: never` in production YAML configurations. Ensure debug flags like `app.dev-mode` default to `false`.
