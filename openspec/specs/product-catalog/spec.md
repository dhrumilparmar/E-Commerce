# product-catalog Specification

## Purpose

Provides comprehensive product category management, enabling administrators to organize products into logical groups with unique naming and safe relationship handling.

## Requirements

### Requirement: Category CRUD Operations
The system SHALL provide REST endpoints for creating, retrieving, updating, and deleting product categories with ID, name, and description.

#### Scenario: Admin creates a category
- **WHEN** an admin sends a POST request to `/api/v1/categories` with valid name and description
- **THEN** the system creates the category and returns 201 Created with the category details

#### Scenario: Admin retrieves categories
- **WHEN** a user or admin sends a GET request to `/api/v1/categories` or `/api/v1/categories/{id}`
- **THEN** the system returns the category list or the specific category details with 200 OK

#### Scenario: Admin updates a category
- **WHEN** an admin sends a PUT request to `/api/v1/categories/{id}` with updated name or description
- **THEN** the system updates the category and returns 200 OK

#### Scenario: Admin deletes an empty category
- **WHEN** an admin sends a DELETE request to `/api/v1/categories/{id}` when no products are attached
- **THEN** the system deletes the category and returns 204 No Content

### Requirement: Unique Category Name
The system SHALL enforce that every category name is unique across the catalog.

#### Scenario: Creating a category with a duplicate name
- **WHEN** an admin attempts to create a category with a name that already exists
- **THEN** the system rejects the request with a conflict error (409 Conflict)

#### Scenario: Updating a category with an existing name
- **WHEN** an admin updates a category with a name already used by another category
- **THEN** the system rejects the update with a conflict error (409 Conflict)

### Requirement: Category Deletion Protection
The system SHALL prevent deletion of a category if products are currently attached to it.

#### Scenario: Deleting a category with associated products
- **WHEN** an admin attempts to delete a category that has one or more products attached
- **THEN** the system prevents deletion and returns an error response (e.g. 400 Bad Request or 409 Conflict) explaining that products are attached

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

### Requirement: Product Structured Attributes
The system SHALL expand the Product data model and API to include structured attributes (Brand, Color, Size).

#### Scenario: Admin assigns attributes during product creation
- **WHEN** an admin creates a product with brand, color, and size attributes specified
- **THEN** the system stores the attributes and returns them in the response

#### Scenario: Admin updates product attributes
- **WHEN** an admin updates a product's brand, color, or size attributes
- **THEN** the system updates the attributes successfully

#### Scenario: API response includes attributes
- **WHEN** a user or admin retrieves product details via GET request
- **THEN** the API response includes the assigned brand, color, and size attributes

### Requirement: Public Paginated Product Listing
The system SHALL provide a public GET endpoint allowing users to fetch active products with page and size parameters and pagination metadata.

#### Scenario: User fetches paginated products successfully
- **WHEN** a user sends a GET request to `/api/v1/products?page=0&size=20`
- **THEN** the system returns a paginated list of products with 200 OK along with total items, total pages, and current page metadata

### Requirement: Faceted Search and Dynamic Filtering
The system SHALL support dynamic filtering of products via optional query parameters (brand, color, size, minPrice, maxPrice) combined with AND operations across different criteria and IN operations for multiple values of the same criterion, while preserving full pagination.

#### Scenario: User applies multiple filters simultaneously
- **WHEN** a user sends a GET request to `/api/v1/products?brand=Nike&color=Red`
- **THEN** the system returns products matching both criteria combined with an AND operation, along with pagination metadata

#### Scenario: User applies multiple values for the same filter
- **WHEN** a user sends a GET request to `/api/v1/products?color=Red,Blue`
- **THEN** the system returns products matching any of the specified values combined with an IN operation

#### Scenario: User applies price range filtering
- **WHEN** a user sends a GET request to `/api/v1/products?minPrice=50&maxPrice=150`
- **THEN** the system returns products within the specified price range
