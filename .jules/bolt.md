## 2026-07-05 - FeedService N+1 Query Optimization
**Learning:** Found an N+1 query issue in the `FeedService` where a database query for music profiles and event room membership was being executed repeatedly inside loops for every nearby user. This can severely degrade performance for large numbers of nearby users.
**Action:** Batched the query using `findByUserIdIn(List<UUID>)` and built a memory lookup map with `Collectors.toMap()` to replace repeated lookups inside loops with O(1) hash map lookups.
