## 2024-06-07 - Avoid N+1 Queries in Feed Generation
**Learning:** `FeedService.getFeed` iterates over nearby users to fetch music profiles and check event room membership, causing multiple N+1 queries during feed generation.
**Action:** Use batched DB queries (`findByUserIdIn`, `findByEventRoomId`) and map the results to memory collections (`Map`, `Set`) to perform O(1) lookups and eliminate N+1 bottlenecks.
