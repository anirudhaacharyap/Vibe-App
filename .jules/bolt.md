## 2024-05-24 - N+1 Queries in Feed Generation
**Learning:** Found N+1 queries in `FeedService.java` where `musicProfileRepository.findByUserId` and `eventRoomMemberRepository.existsByEventRoomIdAndUserId` were called in a loop for each nearby user.
**Action:** Replaced loop queries with batch fetching using `findByUserIdIn` and `findByEventRoomId` and mapping the results to O(1) lookups in memory (Map and Set).
