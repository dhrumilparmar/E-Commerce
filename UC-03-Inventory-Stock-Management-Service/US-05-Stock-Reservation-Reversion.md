## Description: As the system, I want to release reserved stock back into available inventory if a checkout fails, a payment is declined, or an order is cancelled, so that the items can be purchased by other users.

## Acceptance criteria
 - The system listens for order cancellation or payment failure events from the Order Management Service.

 - Upon receiving a failure event, the exact deducted quantities are added back to the available_quantity for the corresponding SKUs.

 - An audit log entry is created to document the manual or automated stock reversion.