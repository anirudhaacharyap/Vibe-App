## 2024-05-23 - Batch Queries in Backend Loop Optimization
**Learning:** Found an N+1 query vulnerability when iterating through nearby users to find common event rooms or fetch music profiles in Spring Boot. It issues a new database query in every iteration of the loop, which degrades performance immensely.
**Action:** Always extract target entity IDs into a list beforehand and utilize Spring Data's `findBy...In(List<UUID> ids)` with `java.util.Set` or `java.util.Map` for batch lookups and O(1) membership checks inside loops.
