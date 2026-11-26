# Spec Delta

## MODIFIED Requirements

### Requirement: Cart Item Management REST Endpoints and Cache Persistence
The system SHALL provide REST endpoints to add an item, update an item's quantity, and delete an item from the active cart, immediately persist state updates to the Redis cache, and reject modifications if the cart is locked for checkout.

#### Scenario: Add an item to the active cart
- **WHEN** a user requests to add an item with a SKU and quantity to their active cart and the cart is not locked
- **THEN** the system updates the cart state and immediately saves it to the Redis cache

#### Scenario: Update an item quantity in the active cart
- **WHEN** a user requests to update the quantity of an existing item in their cart and the cart is not locked
- **THEN** the system updates the item quantity and immediately persists the new state to Redis

#### Scenario: Delete an item from the active cart
- **WHEN** a user requests to remove an item from their cart and the cart is not locked
- **THEN** the system removes the item and immediately updates the Redis cache state

#### Scenario: Reject cart modification when cart is locked for checkout
- **WHEN** a user attempts to add, update, or remove items while the cart is locked for checkout
- **THEN** the system rejects the modification request with a conflict error
