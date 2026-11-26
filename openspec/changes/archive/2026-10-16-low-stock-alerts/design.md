# Design

## Context

See proposal.md for motivation. Real-time stock deduction in `InventoryService` needs to check whether updated `availableQuantity` falls below `lowStockThreshold` and trigger low stock alerts / internal events.

## Goals / Non-Goals

**Goals:**
- Evaluate low stock condition during stock deduction.
- Publish internal low stock event and/or dispatch admin notification containing SKU and remaining quantity.

**Non-Goals:**
- Complex external notification systems (email/SMS gateway integration); focus on internal event emission and logging/alert dispatch mechanism.

## Decisions

- **Event-Driven / Service Notification**: Invoke an internal event publisher or alert service method within the inventory deduction transaction when `availableQuantity <= lowStockThreshold`.
- **Synchronous/Asynchronous Event**: Emit Spring ApplicationEvent (`LowStockEvent`) handled synchronously or asynchronously to log/dispatch admin alert.

## Risks / Trade-offs

- [Alert spam if stock fluctuates repeatedly] → Mitigation: Only trigger alert when stock crosses below threshold or track notification state if required.
