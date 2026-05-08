## 2024-05-24 - N+1 Query in FeedService Fixed
**Learning:** Found N+1 query patterns in `FeedService.java`. The `musicProfileRepository.findByUserId` and `eventRoomMemberRepository.existsByEventRoomIdAndUserId` were called in loops, which triggers N additional queries for N users.
**Action:** Always fetch batched resources with `findByUserIdIn` or equivalent ahead of time, build a Map/Set in-memory, and use it inside loops.
