## 2024-06-11 - Java Spring Boot DB Dependencies
**Learning:** The PostgreSQL Docker build may fail due to '.wh.auxfiles' whiteout errors in this environment, causing DB-dependent tests to fail when trying to start `docker compose up -d postgres`.
**Action:** To verify Java backend compilation and linting without the database context, use `./gradlew build -x test` and `./gradlew check -x test` in `Backend/backend/`.

## 2024-06-11 - Backend N+1 Query Resolution
**Learning:** In the Java Spring Boot backend, avoid N+1 database performance bottlenecks by extracting entity IDs into a list and replacing loop body lookups with a single batched query (e.g., `findAllById(ids)` or `findByUserIdIn`). Then map the batched results by ID (e.g., using `Collectors.toMap()`) for efficient O(1) memory lookup within the loop.
**Action:** When iterating over collections of entities that require related profile lookups, prefer batched repository queries mapping over ID to minimize DB round trips.
