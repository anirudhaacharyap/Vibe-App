## 2024-05-24 - Resolving N+1 Database Bottlenecks in FeedService
**Learning:** In Spring Boot applications, executing individual repository queries inside stream maps or loops creates massive N+1 query bottlenecks that can severely slow down feed generation as user count scales.
**Action:** Always extract entity IDs into a list, run a batch query using `IN`, and map the results by ID (`Collectors.toMap()`) for efficient O(1) memory lookup inside loop bodies. Use Sets for membership testing instead of repeatedly hitting the database.
