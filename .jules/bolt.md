## 2024-10-24 - N+1 Query Bottlenecks in Feeds
**Learning:** Iterating over users and making sequential queries for associated entities (like MusicProfiles and EventRoomMembers) creates N+1 query problems that drastically degrade feed generation performance.
**Action:** Extract user IDs into a list, query related entities using batch queries (e.g. `findByUserIdIn`), map the results into a `Map` or `Set` using Streams with a merge function `(a, b) -> a` (and declare as final for use in lambdas), and perform O(1) memory lookups during the iteration.
