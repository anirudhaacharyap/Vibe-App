## 2025-05-24 - Hardcoded Secrets & Information Leakage
**Vulnerability:** Found hardcoded database passwords, JWT secrets, and Grafana admin passwords in config files. Additionally, Spring Boot was configured to expose stack traces and binding errors (`include-message: always`).
**Learning:** Hardcoding secrets exposes credentials to unauthorized individuals and attackers. Exposing error messages gives attackers insight into internal operations and potential attack vectors.
**Prevention:** Use environment variables for sensitive configurations, falling back to local defaults for dev environments. Set error exposure settings to `never` in Spring Boot.
