## 2024-05-18 - Fix N+1 queries in loop
**Learning:** In the Java Spring Boot backend, avoid N+1 database performance bottlenecks by extracting entity IDs into a list and replacing loop body lookups with a single batched query (e.g., `findAllById(ids)` or `findByUserIdIn`). Then map the batched results by ID (e.g., using `Collectors.toMap()`) for efficient O(1) memory lookup within the loop.
**Action:** Always check the backend code where a list of user identities might be looped through and do query inside. Add IN clause if appropriate.
