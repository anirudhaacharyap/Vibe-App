## 2024-08-07 - Avoid N+1 Queries in Feed Generation
**Learning:** The feed generation algorithm makes O(N) database calls (N = number of nearby users) to fetch `MusicProfile` vectors individually. This causes a massive N+1 query bottleneck because the database latency adds up linearly for large crowds.
**Action:** Extract user IDs into a list, run a single `findByUserIdIn` batched query, and collect the results into an in-memory Map keyed by `UserId` for O(1) lookup.

## 2024-08-07 - Avoid N+1 Queries in Event Member Evaluation
**Learning:** When fetching an active event room for a user, the service iterates over all `EventRoomMember`s and individually queries the database to load their `User` profiles to build `EventMemberDto`s. Similarly, `MatchRepository` is queried individually for matches within a loop.
**Action:** Perform a single batched query to fetch all members (`userRepository.findAllById`) and fetch all matches for the current user (`matchRepository.findAllByUserId`) in a single query outside the loop. Use Maps and Sets to perform O(1) lookups during the dto building phase.
