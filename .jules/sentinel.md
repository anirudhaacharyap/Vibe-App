## 2025-01-20 - Ensure structured JSON output and avoid Map.of NullPointerException
**Vulnerability:** Returning plain exception messages in ResponseEntity could lead to information leakage and inconsistent API contracts. Passing potentially null e.getMessage() directly to Map.of causes a NullPointerException in Java 9+.
**Learning:** Using `Map.of("error", e.getMessage() != null ? e.getMessage() : "Unknown error")` guarantees structured JSON responses and prevents backend crashes due to NPE.
**Prevention:** Always wrap exception messages in structured error JSON objects and explicitly check for null when using `Map.of`.
