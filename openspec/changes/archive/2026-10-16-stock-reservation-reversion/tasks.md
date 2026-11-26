# Tasks

## 1. Stock Reversion Implementation

- [x] 1.1 Create `StockReversionRequest` DTO and update `InventoryService` with `revertStock(StockReversionRequest request)` method, verifying that reverted quantities are added back to available inventory and audit logs are recorded.
- [x] 1.2 Add `POST /api/v1/inventory/revert` endpoint in `InventoryController` and configure security access rules.

## 2. Integration Testing & Verification

- [x] 2.1 Add service layer integration test in `InventoryIntegrationTest` verifying successful stock reversion, audit logging, and rollback on missing SKU.
