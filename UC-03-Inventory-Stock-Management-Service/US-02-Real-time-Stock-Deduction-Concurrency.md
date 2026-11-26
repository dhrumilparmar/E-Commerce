## Description: As the checkout service, I want to deduct stock from the inventory in real-time when an order is confirmed, so that items are not accidentally oversold during high traffic.

## Acceptance criteria
- The stock deduction endpoint accepts a list of SKUs and their requested quantities.

- The system utilizes optimistic locking or row-level database constraints to safely handle concurrent purchase requests.

- If the requested quantity exceeds available_quantity, the database transaction is fully rolled back and an "Out of Stock" exception is thrown to the checkout service.