# Spec Delta

## ADDED Requirements

### Requirement: Cart Item Management REST Endpoints and Cache Persistence
The system SHALL provide REST endpoints to add an item, update an item's quantity, and delete an item from the active cart, and immediately persist state updates to the Redis cache.

#### Scenario: Add an item to the active cart
- **WHEN** a user requests to add an item with a SKU and quantity to their active cart
- **THEN** the system updates the cart state and immediately saves it to the Redis cache

#### Scenario: Update an item quantity in the active cart
- **WHEN** a user requests to update the quantity of an existing item in their cart
- **THEN** the system updates the item quantity and immediately persists the new state to Redis

#### Scenario: Delete an item from the active cart
- **WHEN** a user requests to remove an item from their cart
- **THEN** the system removes the item and immediately updates the Redis cache state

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
