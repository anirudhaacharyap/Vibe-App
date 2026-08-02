## 2025-02-14 - Fix Hardcoded Secrets and Information Leakage
**Vulnerability:** The application contained hardcoded secrets (`app.jwt.secret`, `POSTGRES_PASSWORD`, `GF_SECURITY_ADMIN_PASSWORD`) and leaked exception details in error responses (`server.error.include-message: always`, `server.error.include-binding-errors: always`).
**Learning:** Hardcoded credentials and verbose error messages in configuration files can expose sensitive information and credentials, posing a critical security risk.
**Prevention:** Use environment variables for all secrets (e.g., `${JWT_SECRET:fallback}`) and disable detailed error messages in production configurations (`include-message: never`).
