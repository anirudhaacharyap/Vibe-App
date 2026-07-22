## 2024-06-25 - Resolve N+1 queries in Java Backend
**Learning:** In Spring Data JPA, fetching entities inside a loop (like `findByUserId`) causes N+1 query bottlenecks.
**Action:** Extract IDs, use batch queries (like `findByUserIdIn`), and map the results into memory using `Collectors.toMap` with a merge function `(a, b) -> a` for fast O(1) lookups inside the loop without `IllegalStateException` on duplicates. Ensure the mapped collections are final.
