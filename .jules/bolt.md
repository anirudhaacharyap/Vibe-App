## 2024-05-18 - Eliminated N+1 Queries in FeedService
**Learning:** Found an N+1 query issue in FeedService where DB queries for `MusicProfile` and `EventRoomMember` were made inside loops. This can cause severe latency degradation when iterating over many objects.
**Action:** Always extract entity IDs to a list, perform a single batched query using `findBy<Field>In(List)`, and map the results to a Map or Set to execute lookups in O(1) time within loops.
