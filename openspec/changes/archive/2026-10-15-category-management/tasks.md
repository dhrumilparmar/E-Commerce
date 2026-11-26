# Tasks

## 1. Category Entity & Repository

- [x] 1.1 Create `Category` JPA model entity with id, name, and description fields, and verify compilation succeeds.
- [x] 1.2 Create `CategoryRepository` interface extending JpaRepository, and verify repository tests pass.

## 2. Category Service & Business Logic

- [x] 2.1 Implement `CategoryService` with methods for create, read, update, delete, unique name validation, and deletion protection (checking attached products), and verify unit tests pass.

## 3. Category Controller & Security

- [x] 3.1 Implement `CategoryController` with REST endpoints (`/api/v1/categories`), securing creation, update, and deletion for admin users, and verify controller and integration tests pass.
