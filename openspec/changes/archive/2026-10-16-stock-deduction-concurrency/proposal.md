# Proposal

## Why

To prevent overselling items during high traffic when orders are confirmed, the system requires a real-time stock deduction mechanism that safely handles concurrent purchase requests and rolls back transactions if requested quantities exceed available inventory.

## What Changes

- Add stock deduction service method accepting a list of SKUs and requested quantities.
- Implement concurrency control using optimistic locking (`@Version`) or row-level constraints in the `Inventory` entity and repository.
- Throw an "Out of Stock" exception and fully roll back the transaction if requested quantity exceeds available quantity.

## Capabilities

### New Capabilities
- `inventory-management`: (Modified existing capability) Adds real-time stock deduction with concurrency control and out-of-stock validation.

### Modified Capabilities
- `inventory-management`: Updates existing inventory capability to support bulk stock deduction and optimistic concurrency control.

## Impact

- Modified `Inventory` entity and `InventoryRepository`.
- New stock deduction endpoint and service logic in `InventoryService` and `InventoryController`.
- New exception handling for insufficient stock.
