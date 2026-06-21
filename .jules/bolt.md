## 2026-06-21 - Eliminate N+1 queries in feed generation
**Learning:** Found N+1 query bottlenecks in `FeedService.java` where `findByUserId` and `existsByEventRoomIdAndUserId` were called sequentially within loops for each nearby user.
**Action:** Replaced loop-body DB lookups with batched queries (`findByUserIdIn` and `findByEventRoomId`) and mapped the results to memory (`Map`/`Set`) for O(1) retrieval, strictly avoiding N+1 bottlenecks. Used `Collectors.toMap` with a merge function to prevent `IllegalStateException` on duplicates.
