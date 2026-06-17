## 2024-06-17 - Optimize N+1 Queries in Event and Feed Services
**Learning:** In Spring Boot services looping over users to build DTOs, fetching related data inside the loop (N+1 queries) causes severe performance bottlenecks.
**Action:** Extract user IDs into lists before the loop and use batch queries (e.g., `findAllByIdIn` or custom IN queries) mapped in memory to O(1) structures like Maps or Sets.
