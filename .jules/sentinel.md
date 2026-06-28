## 2024-06-28 - Information Disclosure via Exception Messages in ResponseEntity.badRequest().body()
**Vulnerability:** The application was returning the raw `e.getMessage()` directly in the HTTP response body for `RuntimeException` objects via `ResponseEntity.badRequest().body(e.getMessage())` in `AuthController.java`.
**Learning:** This exposes potentially sensitive internal error details to the client.
**Prevention:** Always catch exceptions and return safe, generic error messages (e.g., "Invalid registration request") instead of exposing the raw exception message.
