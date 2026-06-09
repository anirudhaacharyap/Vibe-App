
## 2024-06-10 - N+1 Query Bottlenecks in Service Loops
**Learning:** Calling JPA repository methods inside loops for each user (like fetching music profiles or checking event room memberships) causes severe N+1 database performance bottlenecks.
**Action:** Instead of querying inside loops, extract the list of target IDs, perform a single batched query (e.g., `findByUserIdIn`), map the results into memory by ID (e.g., using `Collectors.toMap` or a `Set`), and look up values from memory inside the loop.
