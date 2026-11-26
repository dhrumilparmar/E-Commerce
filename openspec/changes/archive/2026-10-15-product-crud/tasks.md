# Tasks

## 1. Product Entity & Repository

- [x] 1.1 Create `Product` JPA model entity with id, sku, name, description, basePrice, and category relation, and verify compilation succeeds.
- [x] 1.2 Create `ProductRepository` interface extending JpaRepository, and verify repository tests pass.

## 2. Product Service & Business Logic

- [x] 2.1 Implement `ProductService` with methods for create, read, update, delete, SKU uniqueness validation, and category existence validation, and verify unit tests pass.

## 3. Product Controller & Security

- [x] 3.1 Implement `ProductController` with REST endpoints (`/api/v1/products`), securing creation, update, and deletion for admin users while allowing read access, and verify controller and integration tests pass.
