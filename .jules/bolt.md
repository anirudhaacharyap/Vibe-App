## 2025-05-24 - N+1 Query Optimization in Feed Generation
**Learning:** When building a feed using streams, querying related data (like MusicProfiles or EventRoomMembers) inside the `.map()` function creates severe N+1 database query bottlenecks.
**Action:** Batch query related data using `findByUserIdIn(userIds)` passing a list of IDs *before* the stream processing, and collect the results into an O(1) memory lookup structure like a Map or Set. This reduces database calls from N to 1.
