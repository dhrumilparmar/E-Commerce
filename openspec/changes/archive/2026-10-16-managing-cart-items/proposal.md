# Proposal

## Why
Users need a robust way to manage their shopping cart by adding items (with product catalog SKU validation and base price retrieval), updating item quantities, and removing items entirely. This ensures accurate cart contents, valid pricing, and immediate Redis cache synchronization before proceeding to checkout.

## What Changes
- Add REST endpoints for cart item management: adding items, updating item quantities, and deleting items from the active cart.
- Integrate cart additions with the Product Catalog Service to verify SKU validity and fetch current base prices.
- Ensure updating quantities and removing items immediately updates the Redis cache state.
- Implement validation rules where attempting to add an item with a negative or zero quantity removes it from the cart or throws a validation error.

## Capabilities

### New Capabilities
- None. (Extends existing `shopping-cart` capability).

### Modified Capabilities
- `shopping-cart`: Add requirements for adding items with Product Catalog Service SKU validation and base price fetching, updating item quantities, deleting items, and handling negative or zero quantity additions.

## Impact
- Cart and Checkout Service REST API endpoints and business logic.
- Redis cache interaction for cart updates.
- Service-to-service communication with the Product Catalog Service.
