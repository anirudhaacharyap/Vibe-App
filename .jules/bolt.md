## 2024-07-04 - Resolve N+1 Query in FeedService for Event Room Membership
**Learning:** When checking event room memberships for nearby users, executing `eventRoomMemberRepository.existsByEventRoomIdAndUserId` inside a loop leads to a severe N+1 query performance bottleneck. Instead of fetching the entire event room members or checking one-by-one, batching the target users is essential.
**Action:** Use a batched DB query scoped to target IDs (`findByEventRoomIdAndUserIdIn`) combined with an O(1) memory lookup (e.g., `HashSet`) to strictly avoid N+1 queries while minimizing memory footprint.
