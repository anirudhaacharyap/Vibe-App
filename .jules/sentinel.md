## 2024-05-23 - Hardcoded JWT Secret in Configuration
**Vulnerability:** A hardcoded JWT secret was found in `application.yaml`.
**Learning:** Hardcoding secrets in configuration files can lead to the secret being leaked in source code repositories, allowing attackers to forge JWTs.
**Prevention:** Use environment variables for sensitive configuration values, falling back to a default value only for local development.