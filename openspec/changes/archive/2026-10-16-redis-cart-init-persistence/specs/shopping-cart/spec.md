# Spec Delta

## Purpose
Provides shopping cart persistence and management backed by Redis cache, enabling low-latency cart operations, session-based guest cart handling, authenticated user cart persistence, and automatic cleanup of abandoned carts via TTL.

## ADDED Requirements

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
