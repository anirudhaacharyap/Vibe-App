
## 2024-05-19 - FeedService N+1 Query Optimization
**Learning:** Found multiple N+1 query patterns in `FeedService.java`. The service was querying `MusicProfile` vectors and `EventRoomMember` memberships one by one in loops while iterating over nearby users. Because feed generation is a hot path with frequent hits and multiple nearby users, these N+1 queries created a significant database bottleneck and severely dragged down response time.
**Action:** Replaced sequential queries inside loops with batched queries (`findByUserIdIn`, `findByEventRoomId`). Stored the batched results in O(1) look-up maps and sets, dramatically reducing the number of SQL queries required for feed generation.
