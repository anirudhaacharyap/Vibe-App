## 2025-05-24 - Fixed Hardcoded Secrets and Information Leakage
**Vulnerability:** Hardcoded database and JWT secrets found in application.yaml, docker-compose.yml, and music_consumer.py. Furthermore, error configurations were set to expose messages and binding errors.
**Learning:** Hardcoded credentials expose sensitive backend components. Detailed error responses provide a vector for information leakage to an attacker regarding backend mechanics.
**Prevention:** Always default to environment variables for sensitive properties, allowing safe fallbacks for local dev. Use explicit 'never' configurations for exposing debug-level internal state details over public interfaces like REST APIs.
