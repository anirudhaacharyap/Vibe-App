## 2024-06-24 - N+1 Query Elimination in Feed and Event Services
**Learning:** Found critical N+1 query bottlenecks in `FeedService.java` and `EventService.java` where related entities (MusicProfile, EventRoomMember, User) were fetched inside loops for each nearby user/member.
**Action:** Replaced loop queries with batched `IN` queries (e.g., `findByUserIdIn`, `findAllById`) and used `Collectors.toMap` for O(1) memory lookups. This prevents massive database roundtrip inflation for large event rooms or feeds.
