# Tasks

## 1. Redis Configuration & Data Model Setup

- [x] 1.1 Configure Spring Data Redis and connection settings in application configuration and verify application startup connects successfully.
- [x] 1.2 Implement Cart and CartItem DTO/domain classes including SKU, quantity, created_at, and updated_at attributes, and verify JSON serialization unit tests pass.

## 2. Cart Service & Redis Repository Implementation

- [x] 2.1 Implement Redis repository/cache operations for storing, retrieving, and updating carts by User ID and Session ID with configured TTL (e.g., 7 days) and verify with service layer integration tests.
- [x] 2.2 Implement CartService business logic supporting cart initialization, item management, retrieval, and guest cart handling, and verify service layer integration tests pass.

## 3. Cart REST Controller & API Endpoints

- [x] 3.1 Implement CartController REST endpoints supporting GET, POST, and PUT operations for cart initialization and persistence for users and guests, and verify with MockMvc integration tests.

## 4. Final Integration and Verification

- [x] 4.1 Execute full build and test suite, verifying Redis cart persistence, TTL expiration behavior, and low-latency retrieval.

## Workflow follow-up

- Archive the change after review and merge requirements are satisfied.
- Verify the archived change specs.
