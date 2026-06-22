## 2024-12-07 - Avoid N+1 issues in FeedService
**Learning:** Found N+1 queries in `FeedService.java` loop where `musicProfileRepository.findByUserId(u.getId())` was called individually for every nearby user. This can be resolved by extracting all `userId`s, executing a batched `findByUserIdIn(ids)`, and turning the result into a `Map` for O(1) loop lookup.
**Action:** Created `findByUserIdIn` method in `MusicProfileRepository.java` to support batched fetching. Same optimization was applied to `EventRoomMemberRepository` for pre-fetching event room members as a `Set` for fast loop lookup.
