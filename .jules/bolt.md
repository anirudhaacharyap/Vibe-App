## 2025-02-18 - Optimize FeedService with Batched Queries
**Learning:** Found N+1 query pattern in `FeedService.java` where database lookups were made inside a loop per nearby user. It is crucial to batch `MusicProfile` and `EventRoomMember` queries to avoid repeated DB calls and load them into memory efficiently for O(1) lookups.
**Action:** Always batch queries for related entities using `findByXIn` instead of querying iteratively within loops.
