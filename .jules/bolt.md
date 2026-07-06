
## 2026-07-06 - Optimize FeedService to fix N+1 problem
**Learning:** When generating large feeds, querying user relationships and profiles inside loops leads to severe N+1 bottlenecks. Using Java Streams map combined with batched DB lookups and `Collectors.toMap` with merge functions prevents DB thrashing and map key collisions.
**Action:** Always extract IDs, fetch data in batches (e.g. `findByIdIn`), and map them to dictionaries before looping over users.
