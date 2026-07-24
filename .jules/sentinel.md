## 2024-05-24 - [CRITICAL] Fix hardcoded JWT secret and info leakage
**Vulnerability:** Hardcoded JWT secret and information leakage (stack traces in responses) in application.yaml.
**Learning:** These settings make development easier but must never be exposed to source control or production. Hardcoded secrets can lead to token forgery, and detailed error messages can expose internal architecture to attackers.
**Prevention:** Use environment variables for all secrets with safe fallbacks for local dev (e.g., `${SECRET:fallback}`). Set `server.error.include-message` and `server.error.include-binding-errors` to `never` to fail securely without leaking implementation details.
