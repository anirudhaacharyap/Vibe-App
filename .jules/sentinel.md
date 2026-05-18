## 2026-05-18 - Fix information leakage in Spring Boot config
**Vulnerability:** Spring Boot application.yaml had `server.error.include-message` and `server.error.include-binding-errors` set to `always`.
**Learning:** This exposes internal exception messages and binding errors to clients, which can be an information leakage vulnerability in a Spring environment.
**Prevention:** Always set these configuration values to `never` in production to avoid exposing internal stack traces or validation messages.
