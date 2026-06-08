## 2024-05-24 - N+1 Queries in Feed Generation
**Learning:** The FeedService iterates over nearby users to fetch MusicProfiles and EventRoom memberships, causing an N+1 query bottleneck because JPA doesn't automatically batch these queries in stream maps/loops.
**Action:** Always extract entity IDs into a List/Set and use batched queries (`findByUserIdIn`, `findByEventRoomId`) with `Collectors.toMap` or `Collectors.toSet` before the loop for O(1) in-memory lookups.
