## 2024-08-08 - Fixed N+1 queries in FeedService
**Learning:** In the Java Spring Boot backend, replacing loops that perform individual lookups with batched queries and memory lookups significantly improves performance by reducing N+1 database queries.
**Action:** When working on backend optimizations, prioritize replacing single DB lookups inside loops with IN queries, storing the results in a final map for fast lookups.
