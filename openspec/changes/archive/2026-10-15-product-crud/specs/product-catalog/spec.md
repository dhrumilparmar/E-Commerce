# Spec Delta

## Purpose

Provides core product management capabilities, allowing administrators to perform CRUD operations on products with unique SKUs and valid category links.

## ADDED Requirements

### Requirement: Product CRUD Operations
The system SHALL provide REST endpoints for creating, retrieving, updating, and deleting products with ID, SKU, name, description, and base price.

#### Scenario: Admin creates a product
- **WHEN** an admin sends a POST request to `/api/v1/products` with valid SKU, name, description, base price, and category reference(s)
- **THEN** the system creates the product and returns 201 Created with the product details

#### Scenario: Admin retrieves products
- **WHEN** a user or admin sends a GET request to `/api/v1/products` or `/api/v1/products/{id}`
- **THEN** the system returns the product list or specific product details with 200 OK

#### Scenario: Admin updates a product
- **WHEN** an admin sends a PUT request to `/api/v1/products/{id}` with updated details
- **THEN** the system updates the product and reflects changes immediately in the database with 200 OK

#### Scenario: Admin deletes a product
- **WHEN** an admin sends a DELETE request to `/api/v1/products/{id}`
- **THEN** the system deletes the product and returns 204 No Content

### Requirement: Product Category Association
The system SHALL require that a product is linked to at least one valid category.

#### Scenario: Creating a product without a category
- **WHEN** an admin attempts to create a product without linking it to any valid category
- **THEN** the system rejects the request with a bad request error (400 Bad Request)

### Requirement: Unique Product SKU
The system SHALL enforce that the product SKU is unique across the catalog.

#### Scenario: Creating a product with a duplicate SKU
- **WHEN** an admin attempts to create a product with a SKU that already exists in the catalog
- **THEN** the system rejects the request with a conflict error (409 Conflict)
