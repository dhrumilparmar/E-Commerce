# Spec Delta

## MODIFIED Requirements

### Requirement: Inventory Stock Initialization
The system SHALL provide REST endpoints allowing administrators to set and initialize stock levels, available quantity, and low stock thresholds for specific product SKUs.

#### Scenario: Admin initializes stock for a product SKU
- **WHEN** an admin sends a POST or PUT request to initialize stock with SKU, available quantity, and low stock threshold
- **THEN** the system stores or updates the inventory record and returns 200 OK or 201 Created with the inventory details

### Requirement: Inventory Stock Querying
The system SHALL provide fast-read REST endpoints allowing users and administrators to query current inventory stock levels and availability by product SKU.

#### Scenario: User or admin queries stock by SKU
- **WHEN** a user or admin sends a GET request to query stock for a specific product SKU
- **THEN** the system returns the current available quantity and low stock threshold with 200 OK

## ADDED Requirements

### Requirement: Real-time Stock Deduction and Concurrency Control
The system SHALL provide a stock deduction endpoint that accepts a list of SKUs and requested quantities, utilizing optimistic locking or database constraints to handle concurrent purchase requests safely and rolling back transactions with an out-of-stock error when requested quantity exceeds available quantity.

#### Scenario: Successful stock deduction for multiple SKUs
- **WHEN** a stock deduction request is submitted with valid SKUs and quantities within available stock limits
- **THEN** the system deducts the quantities from available inventory and returns success

#### Scenario: Insufficient stock triggers rollback and exception
- **WHEN** a stock deduction request specifies a quantity exceeding the available_quantity for any SKU
- **THEN** the transaction is fully rolled back and an out of stock exception is thrown
