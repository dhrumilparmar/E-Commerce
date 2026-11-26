# Proposal

## Why
When checkouts fail, payments are declined, or orders are cancelled, any previously deducted or reserved stock needs to be released back into the available inventory so that other customers can purchase those items. This ensures accurate inventory levels and prevents permanently locked stock.

## What Changes
- Add an endpoint and/or event listener for stock reservation reversion / release (e.g., `POST /api/v1/inventory/revert` or event listener for order cancellation/payment failure).
- Implement stock addition logic in `InventoryService` that increases `available_quantity` by the specified reverted quantities.
- Create an audit log entry (`STOCK_REVERSION`) to document each stock reversion operation in `InventoryAuditLog`.
- Implement robust transaction management and validation to ensure rollback if an SKU is not found during reversion.

## Capabilities

### New Capabilities
- None (modifying existing `inventory-management` capability).

### Modified Capabilities
- `inventory-management`: Add requirements for stock reservation reversion, restocking upon payment failure or order cancellation, and audit logging for stock reversion.

## Impact
- `InventoryService`: Add `revertStock(StockReversionRequest)` method.
- `InventoryController`: Add endpoint for stock reversion.
- `InventoryAuditLog`: Support `STOCK_REVERSION` action type.
- Unit and integration tests for stock reversion and rollback semantics.
