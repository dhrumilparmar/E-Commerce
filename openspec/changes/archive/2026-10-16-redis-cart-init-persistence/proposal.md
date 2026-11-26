# Proposal

## Why
Users need their shopping cart state to persist across sessions so they do not lose selected items when closing or refreshing their browser. Implementing Redis-backed cart persistence ensures low-latency cart retrieval, robust session handling for both authenticated users (via User ID) and guest users (via temporary Session ID), and automatic cleanup of abandoned carts using configurable TTLs.

## What Changes
- **New Capability (`shopping-cart`)**: Introduces Redis-based cart initialization, state persistence, retrieval, and TTL-based lifecycle management.
- **Cart Data Model**: Supports cart items containing SKU and quantity, along with `created_at` and `updated_at` timestamps.
- **Session & User Mapping**: Uses authenticated User ID as the primary key for registered users and temporary Session ID for guest users.
- **TTL Configuration**: Enforces automatic purging of abandoned carts via Redis Time-To-Live (e.g., 7 days).

## Capabilities

### New Capabilities
- `shopping-cart`: Manages shopping cart initialization, Redis persistence, item additions/updates, and TTL-based cleanup for authenticated and guest users.

### Modified Capabilities
- None.

## Impact
- **Dependencies / Infrastructure**: Requires Redis cache integration and configuration.
- **APIs / Services**: New REST endpoints for cart initialization, persistence, retrieval, and management.
- **Data Storage**: In-memory / cached storage in Redis with automatic TTL expiration.
