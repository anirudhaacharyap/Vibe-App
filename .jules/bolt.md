## 2024-05-30 - Fix N+1 queries in Event and Feed Services
**Learning:** The FeedService iterators (e.g., mapping users to music vectors, checking event room membership) perform single-entity database lookups within loops resulting in severe N+1 query performance degradation.
**Action:** Replace single lookups within loops with batched queries (e.g., `findByUserIdIn`, `findByEventRoomId`) to load collections of data first, then perform O(1) in-memory checks using Maps or Sets.
