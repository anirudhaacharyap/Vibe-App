## 2024-05-24 - Fix Hardcoded Secrets and Error Info Leakage
**Vulnerability:** application.yaml and docker-compose.yml contained hardcoded credentials (DB and JWT secret) without environment variable overrides. Furthermore, server.error.include-message was set to always, leaking internal exception messages to the client.
**Learning:** Always use `${ENV_VAR:fallback}` syntax in Spring Boot configuration and docker-compose to allow secure injection of credentials in production while maintaining local dev convenience. In addition, `server.error.include-message` should be `never` in production.
**Prevention:** Review all new `.yaml` and configuration files for hardcoded secrets before merging, and ensure server error properties are secure by default.
