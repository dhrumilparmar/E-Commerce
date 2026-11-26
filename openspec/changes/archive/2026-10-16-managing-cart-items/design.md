# Design

## Context
- See proposal.md for motivation and scope.
- The Cart-Checkout Service manages user active shopping carts and persists state in Redis cache.
- Item management requires communicating with the Product Catalog Service to validate SKUs and fetch current base prices.

## Goals / Non-Goals

**Goals:**
- Implement REST API endpoints for adding items, updating quantities, and deleting items.
- Integrate Product Catalog Service verification for SKU validity and pricing during cart additions.
- Ensure all cart mutations immediately update the Redis cache state.
- Handle zero or negative quantities by removing items or raising validation errors.

**Non-Goals:**
- Checkout payment processing and order placement (handled in subsequent user stories/services).
- Inventory reservation (handled during checkout).

## Decisions

- **Decision 1: REST API design for cart item operations**
  - *Choice*: Provide endpoints (`POST /cart/items`, `PUT /cart/items/{sku}`, `DELETE /cart/items/{sku}` or similar restful routes depending on existing service patterns).
  - *Rationale*: Clear, standard resource-based REST semantics.
- **Decision 2: Product Catalog Service integration**
  - *Choice*: Synchronous REST/gRPC client call from Cart-Checkout Service to Product Catalog Service upon adding an item.
  - *Rationale*: Ensures SKU existence and current pricing are verified before adding to cart.
- **Decision 3: Redis Cache Persistence**
  - *Choice*: Directly update the serialized cart object in Redis upon successful add/update/delete operations.
  - *Rationale*: Guarantees low latency and immediate state synchronization.
- **Decision 4: Zero/Negative Quantity Validation**
  - *Choice*: Validate incoming quantity; if `<= 0`, remove the item from the cart structure or throw a 400 Bad Request validation error.
  - *Rationale*: Prevents invalid quantities in the cart while supporting intuitive removal via zero quantity updates.

## Risks / Trade-offs

- [Product Catalog Service availability] → **Mitigation**: Implement robust error handling and timeout configurations when calling the product catalog service.
- [Redis concurrency / race conditions] → **Mitigation**: Use transactional Redis operations (e.g., WATCH/MULTI/EXEC or atomic redis operations) if multiple concurrent updates occur.
