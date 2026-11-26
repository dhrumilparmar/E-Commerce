## Description: As an inventory manager, I want the system to flag items when their physical availability falls below a defined threshold, so that I can prepare for procurement.

## Acceptance criteria
- When a real-time deduction causes the stock to drop below the low_stock_threshold, the system updates the item's status.

- The system generates an internal event signaling that the item requires attention.

- An alert is dispatched to administrators outlining the affected SKU and the remaining quantity.