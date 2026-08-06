## 2024-08-06 - Optimized FeedService N+1 DB Queries
**Learning:** The FeedService was making N+1 queries to fetch music vectors and event room membership for nearby users within a loop.
**Action:** Replaced the loop queries with a single batched query using `findByUserIdIn` for music profiles and `findByEventRoomIdAndUserIdIn` for event members. The fetched profiles are now stored in memory maps/sets for O(1) lookup inside the loop, significantly boosting performance.
