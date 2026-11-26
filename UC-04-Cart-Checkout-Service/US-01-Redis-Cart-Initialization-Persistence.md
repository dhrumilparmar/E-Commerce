## Description: As a user, I want my shopping cart state to persist across sessions, so that I do not lose my selected items if I close or refresh my browser.

## Acceptance criteria
- Cart data is stored in a Redis cache using the authenticated User ID (or a temporary Session ID for guest users) as the primary key.

- The stored cart data structure includes items (SKU and quantity), created_at, and updated_at.

- The Redis entries have a configured Time-To-Live (TTL) (e.g., 7 days) to automatically purge abandoned carts.

- Fetching the cart retrieves the latest state directly from Redis with minimal latency.