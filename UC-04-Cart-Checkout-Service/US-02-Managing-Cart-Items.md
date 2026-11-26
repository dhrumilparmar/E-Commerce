## Description: As a user, I want to add new items, change their quantities, or remove them entirely from my cart, so that I can finalize what I intend to purchase.

## Acceptance criteria
- REST endpoints exist to add an item, update an item's quantity, and delete an item from the active cart.

- Adding an item communicates with the Product Catalog Service to verify the SKU is valid and to fetch the current base price.

- Updating quantities or removing items immediately updates the Redis cache state.

- Attempting to add an item with a negative or zero quantity removes it from the cart or throws a validation error.