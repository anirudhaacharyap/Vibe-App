## 2024-05-18 - Avoid N+1 queries in loop iterations
**Learning:** In Spring Boot services fetching individual related entities inside loops causes significant N+1 DB bottlenecks.
**Action:** Extract entity IDs and use IN queries combined with Map lookup to batch-fetch entities and resolve in O(1) time.
