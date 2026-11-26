# Tasks

## 1. Inventory Model & Repository

- [x] 1.1 Create `Inventory` entity model with fields for id, sku, availableQuantity, lowStockThreshold, createdAt, and updatedAt, and verify compilation succeeds.
- [x] 1.2 Create `InventoryRepository` interface extending `JpaRepository<Inventory, UUID>` with query method `findBySku(String sku)`, and verify repository compilation succeeds.

## 2. Inventory Service & Controller

- [x] 2.1 Implement `InventoryService` providing methods to initialize/update stock and query stock by SKU, and verify unit tests pass.
- [x] 2.2 Implement `InventoryController` providing REST endpoints for setting stock and querying stock by SKU, and verify integration tests pass.

## Workflow follow-up

- Archive the change after review and verification.
