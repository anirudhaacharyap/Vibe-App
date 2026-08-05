## 2024-05-18 - Prevent Error Leakage & Disable Dev Endpoints
**Vulnerability:** The application was configured to always return full error messages and binding errors in HTTP responses, which could leak sensitive internal application details. Additionally, the dev-mode flag was enabled by default, exposing debugging endpoints like `/api/dev/simulate-event`.
**Learning:** Default configurations in `application.yaml` were set for local development (`always` for error details, `true` for dev-mode), which is unsafe for production deployment.
**Prevention:** Ensure `server.error.include-message` and `server.error.include-binding-errors` are set to `never` (or conditionally enabled only for the `dev` profile) and `app.dev-mode` defaults to `false`.
