## 2024-05-19 - Avoid N+1 Query on EventRoomMember
**Learning:** Checking for single user event room membership within a loop triggers an N+1 query problem, slowing down operations scaling with user counts.
**Action:** Extract all IDs into a list and replace single database checks within the loop by using a single batched database query (`findByEventRoomIdAndUserIdIn`) mapped to an O(1) in-memory lookup.
