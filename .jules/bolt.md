## 2024-05-24 - N+1 Query Elimination in FeedService
**Learning:** The FeedService suffered from N+1 query bottlenecks when retrieving MusicProfiles and checking EventRoomMemberships within loops over nearby users.
**Action:** Replaced loop queries with batched `IN` queries (e.g., `findByUserIdIn`) and used O(1) maps/sets in memory to fetch related data efficiently without excessive database calls.
