## 2026-05-31 - Securing Spring Boot Configs
**Vulnerability:** Hardcoded database password and JWT secret in `application.yaml`, along with verbose error messages exposed via HTTP responses.
**Learning:** Spring Boot's `application.yaml` uses `${VAR:fallback}` syntax which allows easy integration of environment variables without breaking local dev. Verbose errors (`include-message: always`) leak internal details to clients and must be explicitly disabled in production.
**Prevention:** Always extract credentials to environment variables with sane local fallbacks in `application.yaml`. Always set `server.error.include-message` and `server.error.include-binding-errors` to `never`.
