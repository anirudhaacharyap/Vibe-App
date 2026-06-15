## $(date +%Y-%m-%d) - Optimize N+1 queries in FeedService
**Learning:** Using loop-based database queries causes N+1 bottlenecks.
**Action:** Replace loop queries with batched `IN` queries (e.g. `findByUserIdIn`) and collect into Maps/Sets for O(1) lookups during iteration.
