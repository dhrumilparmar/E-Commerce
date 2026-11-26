# Design

## Context
See proposal.md for motivation. The system requires Redis-backed shopping cart management to support persistence across browser sessions/refreshes, handling both authenticated users (User ID key) and guest users (temporary Session ID key), with item SKU/quantity tracking and TTL-based expiration.

## Goals / Non-Goals

**Goals:**
- Provide low-latency cart state reads and writes using Redis `RedisTemplate` / `StringRedisTemplate` or Spring Data Redis.
- Support dual primary key strategies: User ID (for authenticated users) and Session ID (for guest users).
- Implement configurable TTL (e.g., 7 days) on cart keys to automatically purge abandoned carts.
- Define clean controller, service, and repository/cache layers following project architecture.

**Non-Goals:**
- Permanent database persistence of abandoned shopping carts (Redis TTL handles expiration).
- Checkout payment processing and inventory stock deduction (handled in downstream cart-checkout / inventory services).

## Decisions

- **Decision 1: Redis Data Structure and Serialization**
  - *Choice*: Store cart as JSON string or hash in Redis using Spring Data Redis with Jackson JSON serialization.
  - *Rationale*: JSON serialization allows flexible nested structure (cart items list with SKU and quantity, timestamps) while remaining human-readable and easy to inspect.
  - *Alternatives considered*: Redis Hashes (complex nested lists require multi-key or JSON plugin), Java serialization (fragile across version updates).

- **Decision 2: Key Naming Convention**
  - *Choice*: Prefix keys with `cart:user:<userId>` or `cart:session:<sessionId>`.
  - *Rationale*: Prevents key collisions and simplifies monitoring / prefix scanning if needed.

- **Decision 3: TTL Management**
  - *Choice*: Set expiration TTL (7 days) on every cart update / save operation.
  - *Rationale*: Ensures active carts extend their lifespan while abandoned carts automatically expire after 7 days of inactivity.

## Risks / Trade-offs

- [Redis Availability] → If Redis goes down, cart state is temporarily unavailable. Mitigation: Configure resilient Redis connection pooling and health checks.
- [Session Migration on Login] → When a guest user logs in, their guest cart (Session ID) should ideally merge or transfer to their user cart (User ID). Mitigation: Provide a cart merge utility method upon authentication login events.
