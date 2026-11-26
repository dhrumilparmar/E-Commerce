# Design

## Context

- As users proceed from the shopping cart to checkout, the cart state needs to be locked against concurrent modifications.
- Inventory availability must be verified synchronously with the Inventory & Stock Management Service.
- Validated cart sessions must be securely converted into Checkout Session objects for downstream payment processing.

## Goals / Non-Goals

**Goals:**
- Implement a transactional checkout initialization flow that locks carts in Redis.
- Perform synchronous HTTP/gRPC calls to verify SKU stock levels against Inventory & Stock Management Service.
- Handle out-of-stock scenarios gracefully (unlock cart, return specific out-of-stock item details).
- Generate secure checkout session tokens/objects on success.

**Non-Goals:**
- Handling payment processing or billing execution (handled by Payment & Billing Service).
- Order fulfillment or warehouse shipping logic.

## Decisions

### Decision 1: Redis Distributed Lock / State Flag for Cart Locking
- **Choice**: Use a Redis key/flag (e.g. `cart:lock:<cart_id>`) or a state attribute inside the Redis cart hash with a short TTL to prevent race conditions and concurrent modifications during checkout.
- **Rationale**: Redis is already used for cart storage, providing atomic operations and fast lookup/locking.
- **Alternatives Considered**: Database pessimistic locking (slower, adds DB load for session state).

### Decision 2: Synchronous Inventory Service Communication
- **Choice**: Make a direct synchronous REST call from the Cart/Checkout Service to the Inventory & Stock Management Service.
- **Rationale**: Checkout initialization requires an immediate, definitive answer on stock availability before reserving or proceeding to payment.
- **Alternatives Considered**: Asynchronous event publishing (unsuitable for immediate blocking validation required during checkout initiation).

## Risks / Trade-offs

- [Inventory Service Latency / Outage] → Mitigation: Implement circuit breaking, request timeouts, and appropriate error handling so checkout fails safely without leaving carts permanently locked.
- [Deadlocked / Stuck Cart Locks] → Mitigation: Set a strict TTL (e.g., 5-10 minutes) on the checkout cart lock so stale locks automatically expire if a user abandons checkout mid-initialization.
