# Tasks

## 1. Faceted Search & Dynamic Filtering

- [x] 1.1 Update `ProductRepository` to extend `JpaSpecificationExecutor<Product>` and create `ProductSpecification` builder supporting brand, color, size, and price filters with AND/IN semantics, and verify compilation succeeds.
- [x] 1.2 Update product service and controller endpoints to accept optional filter query parameters alongside pagination parameters, and verify unit and integration tests pass.
