## 2025-02-15 - Hardcoded secrets and insecure configs
**Vulnerability:** The application had hardcoded JWT secrets, exposed internal exception messages in responses, and enabled development endpoints in production.
**Learning:** These settings, while convenient for local development, create significant information leakage and unauthorized access risks if accidentally deployed to production without environment variable fallbacks or explicit environment overrides.
**Prevention:** Always use environment variable fallbacks for secrets (e.g., `${JWT_SECRET:fallback}`) and explicitly set secure defaults (e.g., `include-message: never`, `dev-mode: false`) in base configuration files, overriding them only in dev-specific profiles.
