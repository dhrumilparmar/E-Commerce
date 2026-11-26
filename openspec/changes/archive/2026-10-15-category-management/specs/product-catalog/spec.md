# Spec Delta

## Purpose

Provides comprehensive product category management, enabling administrators to organize products into logical groups with unique naming and safe relationship handling.

## ADDED Requirements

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
