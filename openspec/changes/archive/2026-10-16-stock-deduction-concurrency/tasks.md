# Tasks

## 1. Inventory Optimistic Locking & Deduction Service

- [x] 1.1 Add `@Version` field to `Inventory` entity and update `InventoryRepository` or service methods to support safe stock deduction and transaction rollback when quantity exceeds available stock, and verify compilation succeeds.
- [x] 1.2 Implement stock deduction endpoint in `InventoryController` and verify unit and integration tests pass for successful deduction and insufficient stock scenarios.

## Workflow follow-up

- Archive the change after review and verification.
