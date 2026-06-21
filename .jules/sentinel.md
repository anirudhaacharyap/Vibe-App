## 2024-05-24 - Structured Error Responses in Controllers
**Vulnerability:** Returning plain text error messages in API responses (`ResponseEntity.badRequest().body(e.getMessage())`).
**Learning:** Returning raw strings for errors can lead to inconsistent API parsing on the client side, and can inadvertently expose raw stack traces or internal exception details if exceptions are unhandled or directly piped into the response without formatting. Structured JSON ensures consistent boundaries and mitigates simple string injection.
**Prevention:** Always wrap error messages in a structured JSON object, such as `Map.of("error", e.getMessage())`.
