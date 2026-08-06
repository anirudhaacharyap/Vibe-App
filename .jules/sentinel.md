## 2024-05-24 - Information Leakage Prevention in Spring Boot
**Vulnerability:** Spring Boot application.yaml was configured to expose detailed error messages and binding errors (`include-message: always`, `include-binding-errors: always`), leading to potential information leakage (like stack traces and internal logic) in API responses.
**Learning:** Development configurations often accidentally persist into production environments unless explicitly sanitized or environment-gated.
**Prevention:** Ensure `server.error.include-message` and `server.error.include-binding-errors` are set to `never` globally in `application.yaml`.
