## 2024-05-27 - Information Leakage in Spring Boot Configuration
**Vulnerability:** Spring Boot's `server.error.include-message` and `server.error.include-binding-errors` were set to `always` in `application.yaml`, which can leak sensitive stack traces and validation details to clients on 500/400 errors.
**Learning:** Default Spring Boot configuration for error properties can expose internal workings if not explicitly secured for production. The memory context explicitly warned against this for this specific repo.
**Prevention:** Always ensure `server.error.include-message` and `server.error.include-binding-errors` are set to `never` in production configurations to prevent information disclosure.
