## 2024-06-10 - Hardcoded JWT Secret & Information Leakage
**Vulnerability:** The application used a hardcoded JWT secret in `application.yaml` and exposed internal exception messages by setting `server.error.include-message` and `server.error.include-binding-errors` to `always`.
**Learning:** Hardcoded credentials can lead to complete authentication bypass if leaked. Exposing error details can provide attackers with information about the internal workings of the system.
**Prevention:** Use environment variables for all secrets with sensible fallbacks for local development (`${VAR_NAME:fallback}`). Ensure error properties are set to `never` in production configurations to prevent information leakage.
