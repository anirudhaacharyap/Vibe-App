## 2026-05-21 - Information Leakage in Spring Boot Default Error Responses
**Vulnerability:** Spring Boot's default error handling in `application.yaml` was configured with `server.error.include-message: always` and `server.error.include-binding-errors: always`. This could leak sensitive internal system details, stack traces, and validation internals to clients on errors.
**Learning:** Spring Boot's default error properties, while helpful during local development, must be explicitly disabled (`never`) in configuration intended for production, to prevent information disclosure.
**Prevention:** Ensure `server.error.include-message` and `server.error.include-binding-errors` are strictly set to `never` in production `application.yaml` configurations.
