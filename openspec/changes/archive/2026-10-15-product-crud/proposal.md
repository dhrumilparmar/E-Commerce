# Proposal

## Why

Administrators need the ability to manage core product data (SKU, name, description, base price) linked to valid categories so that new inventory can be added to the catalog and made available to users.

## What Changes

- Add CRUD REST endpoints for Products (`/api/v1/products`) supporting creation, retrieval, updating, and deletion of products.
- Enforce that a product must be linked to at least one valid category.
- Enforce that the product SKU is unique across the catalog.
- Ensure updates to product details are reflected immediately in the database.
- Restrict product mutation endpoints (create, update, delete) to authorized admin users.

## Capabilities

### New Capabilities
- `product-catalog`: Covers core product management, including product CRUD REST endpoints, SKU uniqueness, valid category association, and immediate database reflection.

### Modified Capabilities
_(none)_

## Impact

- **API**: New REST endpoints under `/api/v1/products` (GET, POST, PUT, DELETE).
- **Data Model**: New `Product` entity/table with fields for ID, SKU, name, description, base price, and relationship to `Category`.
- **Security**: Product management endpoints require admin role authorization.
