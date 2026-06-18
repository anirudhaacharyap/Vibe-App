## 2025-02-18 - Optimizing N+1 query problem in FeedService

**Learning:** Backend loops iterating through DB entities often do individual lookups leading to N+1 queries. In `FeedService.java`, iterating over users and executing `existsByEventRoomIdAndUserId` for each causes severe performance degradation as user counts increase.
**Action:** Always refactor iterative database lookups by batched query (e.g. `findByEventRoomId`) and storing results in an O(1) collection like `java.util.HashSet` before the loop.
