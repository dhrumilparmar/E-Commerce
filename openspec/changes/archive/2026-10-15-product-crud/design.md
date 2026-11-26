# Design

## Context

See proposal.md for motivation. The project is a Spring Boot application using Spring Data JPA, Spring Security, and relational persistence. Products will be modeled as a `Product` entity linked to `Category`.

## Goals / Non-Goals

**Goals:**
- Implement `Product` JPA entity, repository, service, and controller following project conventions.
- Enforce SKU uniqueness and category existence validation.
- Secure product mutation endpoints for admin users while allowing read access.

**Non-Goals:**
- Inventory stock tracking / warehouse management.

## Decisions

- **Data Model**: `Product` entity with fields (`id`, `sku`, `name`, `description`, `basePrice`, and relationship to `Category`).
- **API Endpoints**: RESTful design under `/api/v1/products`:
  - `GET /api/v1/products` (list products)
  - `GET /api/v1/products/{id}` (get product by id)
  - `POST /api/v1/products` (create product, admin only)
  - `PUT /api/v1/products/{id}` (update product, admin only)
  - `DELETE /api/v1/products/{id}` (delete product, admin only)

## Risks / Trade-offs

- [Invalid category reference] → Mitigation: Validate that category ID(s) exist in the database before persisting the product.
