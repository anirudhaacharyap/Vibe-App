## 2024-05-14 - N+1 query bottlenecks in loop lookups
**Learning:** In the Java Spring Boot backend, replacing loop body lookups with a single batched query (e.g., `findAllById(ids)`) prevents severe performance bottlenecks by eliminating N+1 queries.
**Action:** Extract entity IDs into a list and replace loop body lookups with batched queries mapped into an O(1) memory lookup within the loop.
