## 2024-10-24 - Prevent Hardcoded JWT Secret Exposure
**Vulnerability:** The JWT secret was hardcoded in `application.yaml`, exposing a critical security vulnerability if the repository is ever compromised.
**Learning:** Hardcoded credentials should never be committed to the repository, as they allow attackers to bypass authentication or access sensitive data.
**Prevention:** Use environment variables (e.g., `${JWT_SECRET}`) with fallbacks for local development to ensure production secrets are managed securely outside of the codebase.
