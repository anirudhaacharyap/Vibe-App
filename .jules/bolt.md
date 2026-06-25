## $(date +%Y-%m-%d) - Optimize FeedService N+1 queries
**Learning:** Checking event room membership and music profiles inside loops (`existsByEventRoomIdAndUserId` and `findByUserId`) caused severe N+1 query performance bottlenecks in `FeedService`. Memory bloat can be avoided by scoping the batch queries to `findByUserIdIn` using exactly the target IDs.
**Action:** Always extract target IDs into a list and use batched query methods like `findByUserIdIn` and map the results (`Collectors.toMap` / `HashSet`) before the loop for O(1) in-memory lookups.
