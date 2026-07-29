## 2024-05-24 - Secure Application Configurations
**Vulnerability:** Hardcoded credentials (DB, JWT, Grafana), debug error messages exposed (info leakage), and dev mode enabled in production.
**Learning:** Spring Boot and Docker configurations often default to insecure setups for developer convenience, which can easily leak into production environments.
**Prevention:** Always use environment variable fallbacks (e.g., `${VAR:default}`) for secrets, disable detailed error messages (`include-message: never`), and gate dev controllers with flags that default to `false`.
