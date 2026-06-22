## 2026-06-22 - [Prevent NullPointerException in Spring Boot Error Responses]
**Vulnerability:** [Information Leakage / Denial of Service potential due to unhandled NullPointerException when using `Map.of("error", e.getMessage())` with a null exception message in Java 9+.]
**Learning:** [Java 9+ `Map.of()` explicitly forbids `null` values and will throw a `NullPointerException`. In Spring Boot controllers, returning error messages like `ResponseEntity.badRequest().body(Map.of("error", e.getMessage()))` can lead to this issue if `e.getMessage()` is null.]
**Prevention:** [Always check for null before putting variables into `Map.of()`, e.g., `e.getMessage() != null ? e.getMessage() : "Unknown error"`, or use a custom DTO that allows null values.]
