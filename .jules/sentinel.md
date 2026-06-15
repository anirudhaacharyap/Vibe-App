## 2024-06-15 - Prevent Information Leakage and Hardcoded Secrets in Spring Boot
**Vulnerability:** Spring Boot exposed internal exceptions (`include-message: always`), and the JWT secret was fully hardcoded in `application.yaml`.
**Learning:** Exposing detailed error messages leaks internal system info. Hardcoding secrets without env var fallbacks prevents secure production deployments.
**Prevention:** Configure `server.error.include-message: never` and `server.error.include-binding-errors: never`. Use env var fallbacks like `${JWT_SECRET:fallback}` for secrets.
