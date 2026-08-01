## 2023-08-01 - Fix N+1 Query in Feed and Event Services
**Learning:** Found N+1 queries in `FeedService.java` where `musicProfileRepository.findByUserId` and `eventRoomMemberRepository.existsByEventRoomIdAndUserId` were called in a loop for nearby users. Also in `EventService.java` for fetching user details in event rooms.
**Action:** Created custom repository methods to fetch by list of UserIds and batched the queries before processing loop logic using standard hash maps for efficient lookup.
