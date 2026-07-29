## 2025-02-18 - Fix N+1 queries in FeedService
**Learning:** N+1 queries in Spring Data JPA can severely bottleneck the backend, especially when fetching data for nearby users in a feed loop.
**Action:** Batch fetch dependent records (like `MusicProfile` or `EventRoomMember`) using `findByUserIdIn` or similar IN-clause queries prior to the loop. Convert the result set into a Map for O(1) memory lookup inside the loop, preventing multiple sequential database calls.
