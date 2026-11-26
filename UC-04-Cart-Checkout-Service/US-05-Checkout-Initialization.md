## Description: As a user proceeding to checkout, I want my cart to be validated against actual warehouse stock, so that I do not pay for items that are no longer available.

## Acceptance criteria
- A checkout endpoint is triggered that locks the Redis cart state, preventing further add/update/remove modifications.

- The service makes a synchronous call to the Inventory & Stock Management Service to verify that the requested quantities for all SKUs are still available.

- If inventory is insufficient, the checkout is halted, the cart is unlocked, and the user is notified of the out-of-stock items.

- If successful, the cart state is converted into a secure Checkout Session object, ready to be passed to the Payment & Billing Service.