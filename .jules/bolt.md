## 2024-05-24 - FeedService N+1 Query Fix
**Learning:** `FeedService` was individually querying `MusicProfile` and `EventRoomMember` records inside a loop over `nearbyUsers`, resulting in an N+1 query bottleneck.
**Action:** Extract user IDs into a list and use Spring Data JPA `IN` queries (e.g., `findByUserIdIn`) to fetch batch data. Map the results by user ID for efficient O(1) in-memory lookups inside the loop, significantly reducing database roundtrips.
