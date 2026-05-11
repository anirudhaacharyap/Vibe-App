## 2024-05-11 - Fix N+1 query in MatchService
**Learning:** Extracting entity IDs into a list and replacing loop body lookups with a single batched query mapped to a Map (`Collectors.toMap()`) fixes N+1 database performance bottlenecks efficiently in this Spring Boot application.
**Action:** Always check for repeated `.findById()` calls in loops and batch them using `.findAllById()` mapping the result to a Map for O(1) loop-time retrieval.
