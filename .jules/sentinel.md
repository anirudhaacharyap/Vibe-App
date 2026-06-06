## 2024-06-06 - Prevent Information Leakage in Spring Boot Error Responses
**Vulnerability:** The Spring Boot backend was configured with `server.error.include-message: always` and `server.error.include-binding-errors: always` in `application.yaml`, which could expose internal exception messages and stack traces to clients, leading to information leakage.
**Learning:** Spring Boot's default error handling can leak sensitive internal state if not configured properly, especially in development configurations that are accidentally deployed to production.
**Prevention:** Explicitly set `server.error.include-message: never` and `server.error.include-binding-errors: never` in production configuration files to ensure only generic error messages are returned to clients.
