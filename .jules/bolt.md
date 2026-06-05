## 2024-05-18 - Avoid N+1 DB Queries in Backend Loop Iteration
**Learning:** In Spring Boot backend services like `FeedService`, looping over a list of User entities and performing a DB look-up for each item (such as querying `MusicProfile` or checking if an `EventRoomMember` exists) causes an O(N) queries pattern.
**Action:** Extract the keys (like User IDs) from the list before the loop, query the database using a batched `IN` query, and convert the result into an O(1) hash map or set lookup mechanism inside the loop.
