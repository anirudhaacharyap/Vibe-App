## 2024-07-25 - N+1 Query in EventService
**Learning:** Found an N+1 query vulnerability in `EventService.java` where checking for `Optional<User> userOpt = userRepository.findById(...)` and `matchRepository.existsBetweenUsers(...)` was done within a `for` loop across potentially many `EventRoomMember`s.
**Action:** Replaced loop lookups with batched `findAllById` and a custom JPQL `@Query` in `MatchRepository.java` using `IN`. Also populated `.jules/bolt.md` to document this critical codebase-specific performance learning.
