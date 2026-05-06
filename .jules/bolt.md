## 2024-05-19 - Feed Generation Optimization
**Learning:** Found an N+1 query problem in the FeedService where it was querying `musicProfileRepository` and `eventRoomMemberRepository` inside a loop for every nearby user. This can severely degrade performance as the number of nearby users grows.
**Action:** Always look for loops containing database queries and refactor them to batch fetch the data beforehand using `IN` clauses, then map the results in memory using Maps or Sets for O(1) lookups.
