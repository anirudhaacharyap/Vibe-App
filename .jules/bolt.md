## 2024-05-24 - N+1 Query Optimization in FeedService
**Learning:** FeedService processes multiple users nearby. Calling `findByUserId` individually for `MusicProfile` or checking `existsByEventRoomIdAndUserId` in a loop causes significant N+1 DB bottlenecks when there are many nearby users.
**Action:** Use batch operations (`findByUserIdIn`, `findByEventRoomIdAndUserIdIn`) mapped to in-memory `Map` or `Set` lookups inside loops to guarantee O(1) performance and avoid repeated DB calls.
