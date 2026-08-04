## 2024-05-18 - Avoid N+1 Query in FeedService with O(1) Lookups
**Learning:** In backend services (e.g., FeedService.java), loops over large collections performing individual lookups (like querying MusicProfile or EventRoomMember by ID) cause severe N+1 database performance bottlenecks.
**Action:** Optimize by extracting a list of IDs, using batched DB queries (e.g., `findByUserIdIn`), and mapping results into a Map or Set for efficient O(1) memory lookup within the loop.
