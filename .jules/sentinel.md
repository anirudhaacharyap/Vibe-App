## 2024-05-27 - Fix structured JSON error response
**Vulnerability:** Controller methods returning plain string errors can leak unhandled exception stack traces if the exception message is null (e.g. from an NPE), and `Map.of()` fails if either key or value is null.
**Learning:** Returning `Map.of("error", e.getMessage())` directly without null checking can cause `NullPointerException`, crashing the request handling and worsening security by potentially leaking a stack trace via a 500 error.
**Prevention:** Always ensure values are non-null when using `Map.of` or similar structured collections, e.g. `Map.of("error", e.getMessage() != null ? e.getMessage() : "An error occurred")`.
