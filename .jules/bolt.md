## 2024-05-24 - N+1 Query Optimization in FeedService
**Learning:** Fetching data individually in a loop (N+1 query) significantly slows down operations like feed generation. Extracting IDs and batch fetching data into memory structures (like Map or Set) allows for O(1) lookups inside the loop, avoiding database bottlenecks.
**Action:** Always prefer batched queries (`findByIdIn`) followed by in-memory grouping/mapping over iterative database calls when processing lists of entities.
