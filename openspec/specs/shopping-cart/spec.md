# shopping-cart Specification

## Purpose
Provides shopping cart persistence and management backed by Redis cache, enabling low-latency cart operations, session-based guest cart handling, authenticated user cart persistence, and automatic cleanup of abandoned carts via TTL.

## Requirements

### Requirement: Redis-Based Cart Storage and Primary Key Mapping
The system SHALL store shopping cart data in a Redis cache using the authenticated User ID for registered users or a temporary Session ID for guest users as the primary key.

#### Scenario: Guest user cart initialization and storage
- **WHEN** a guest user adds items to a cart or initializes a cart with a temporary Session ID
- **THEN** the system stores the cart in Redis keyed by the Session ID

#### Scenario: Authenticated user cart initialization and storage
- **WHEN** an authenticated user performs cart operations with a valid User ID
- **THEN** the system stores the cart in Redis keyed by the User ID

### Requirement: Cart Data Structure
The stored cart data structure MUST include a list of cart items (each containing SKU and quantity), along with `created_at` and `updated_at` timestamps.

#### Scenario: Cart data structure validation on save or retrieval
- **WHEN** a shopping cart is retrieved or saved in Redis
- **THEN** the payload contains items with SKU and quantity, plus `created_at` and `updated_at` timestamps

### Requirement: Redis Time-To-Live (TTL) Configuration for Abandoned Carts
The system SHALL configure Redis entries with a Time-To-Live (TTL) (e.g., 7 days) to automatically purge abandoned carts upon expiration.

#### Scenario: Cart expiration via TTL
- **WHEN** a shopping cart remains inactive for the configured TTL duration (e.g., 7 days)
- **THEN** Redis automatically evicts and purges the cart entry

### Requirement: Low-Latency Cart Retrieval
The system SHALL provide endpoints that retrieve the latest shopping cart state directly from Redis with minimal latency.

#### Scenario: Fast retrieval of shopping cart state
- **WHEN** a request is made to fetch the shopping cart for a given User ID or Session ID
- **THEN** the system retrieves and returns the latest cart state directly from Redis with low latency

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

### Requirement: Product Catalog SKU Validation and Base Price Retrieval during Item Addition
The system SHALL communicate with the Product Catalog Service when adding an item to verify that the SKU is valid and to fetch its current base price.

#### Scenario: Successful SKU validation and price retrieval
- **WHEN** a user adds an item with a SKU to the cart
- **THEN** the system calls the Product Catalog Service to verify SKU validity and retrieve the current base price

#### Scenario: Invalid SKU handling during cart addition
- **WHEN** a user attempts to add an item with an invalid or non-existent SKU
- **THEN** the system rejects the addition and throws a validation error

### Requirement: Negative or Zero Quantity Handling on Cart Addition
The system SHALL remove the item from the cart or throw a validation error when attempting to add an item with a negative or zero quantity.

#### Scenario: Adding item with zero quantity
- **WHEN** a user attempts to add an item with a quantity of zero
- **THEN** the system removes the item from the cart or returns a validation error

#### Scenario: Adding item with negative quantity
- **WHEN** a user attempts to add an item with a negative quantity
- **THEN** the system removes the item from the cart or returns a validation error
