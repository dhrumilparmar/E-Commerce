# Design

## Context
See proposal.md - Why. We need a robust mechanism to release reserved stock back into available inventory upon order cancellation or payment failure.

## Goals / Non-Goals

**Goals:**
- Provide `revertStock` method in `InventoryService` and a corresponding REST endpoint (`POST /api/v1/inventory/revert`).
- Ensure transactional integrity (rollback if SKU is not found).
- Create audit log entry (`STOCK_REVERSION`) for each reverted item.

**Non-Goals:**
- Full distributed transaction saga coordination (handled via direct service REST calls or event listeners).

## Decisions

- **DTO Design**: Reuse or create `StockDeductionRequest` structure (or `StockReversionRequest` with items list containing `sku` and `quantity`).
- **Audit Logging**: Record `STOCK_REVERSION` action in `InventoryAuditLog` matching existing audit patterns.
- **Transaction Management**: Annotate `revertStock` with `@Transactional` to ensure atomicity.

## Risks / Trade-offs

- [Concurrent Updates] → Handled via `@Version` optimistic locking on `Inventory` entity if needed.
