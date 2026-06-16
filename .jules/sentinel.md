## 2023-10-27 - Fix hardcoded JWT secret and information leakage in configuration
**Vulnerability:** Hardcoded JWT secret and overly verbose error configurations in `application.yaml` could lead to forged tokens and information leakage via stack traces in HTTP responses.
**Learning:** Spring Boot configurations should use environment variable fallbacks for secrets (e.g., `${JWT_SECRET:fallback}`) and `server.error.include-message: never` to prevent sensitive data exposure.
**Prevention:** Avoid committing hardcoded secrets to version control and disable detailed error messages in production configurations by default.
