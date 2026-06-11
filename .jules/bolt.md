## 2024-05-24 - N+1 Queries in Feed Generation
**Learning:** Found an N+1 query bottleneck in `FeedService.getFeed` where `musicProfileRepository.findByUserId()` was called inside a loop for every nearby user. This codebase heavily uses Spring Data JPA, and iterating over entities and calling repository methods individually degrades performance significantly as the number of users grows.
**Action:** Always batch fetch related entities by extracting IDs into a list and using custom `findBy...In` JPQL queries. Collect the results into a `Map` for O(1) memory lookup during the iteration.
