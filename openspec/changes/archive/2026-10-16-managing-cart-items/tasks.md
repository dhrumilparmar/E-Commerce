# Tasks

## 1. Product Catalog Service Integration & SKU Validation

- [x] 1.1 Implement client/service call integration to Product Catalog Service for SKU validation and base price fetching, and verify service integration tests pass with catalog database verification.
- [x] 1.2 Implement validation logic for item addition rejecting invalid SKUs, and verify rejection behavior via service integration tests.

## 2. Cart Item Management & Redis Cache Persistence

- [x] 2.1 Implement add item endpoint supporting SKU verification, base price retrieval, and immediate Redis cache update, and verify item addition via integration tests.
- [x] 2.2 Implement update item quantity endpoint updating the cart state in Redis, and verify quantity modification via integration tests.
- [x] 2.3 Implement delete item endpoint removing items from the active cart and updating Redis cache state, and verify deletion via integration tests.
- [x] 2.4 Implement negative or zero quantity handling (removing items or throwing validation errors) and verify behavior via test cases.

## Workflow follow-up

- Archive the change after implementation and verification are complete.
