## 2024-05-18 - Optimize Event Room N+1 Queries
**Learning:** Checking for user existence in an Event Room during a loop using `existsByEventRoomIdAndUserId` triggers an N+1 query problem, creating significant overhead in the Feed generation process.
**Action:** When evaluating multiple users' presence in a single entity (like an Event Room), fetch all members of that entity into a `HashSet` once using `findByEventRoomId`, and use O(1) `.contains()` checks inside the loop instead.
