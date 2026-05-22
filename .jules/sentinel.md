## 2025-05-22 - Fix hardcoded JWT secret
**Vulnerability:** Hardcoded JWT secret (`app.jwt.secret`) in `Backend/backend/src/main/resources/application.yaml`.
**Learning:** Hardcoded credentials or secrets in application configuration files can lead to critical security vulnerabilities, allowing attackers to forge tokens if the configuration is leaked or checked into source control.
**Prevention:** Always use environment variables (e.g., `${JWT_SECRET}`) to inject secrets dynamically during application startup.
