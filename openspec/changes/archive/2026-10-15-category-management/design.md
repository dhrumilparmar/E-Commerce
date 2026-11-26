# Design

## Context

See proposal.md for motivation. The project is a Spring Boot application using Spring Data JPA, Spring Security with JWT authentication, and MySQL/H2 for persistence. Product categories will be modeled as a JPA entity (`Category`) with REST endpoints under `/api/v1/categories`.

## Goals / Non-Goals

**Goals:**
- Implement `Category` entity, repository, service, and controller following existing architectural patterns (similar to user service layers).
- Provide robust validation for unique category names.
- Enforce business rules preventing deletion of categories associated with products.
- Secure category creation, update, and deletion endpoints for admin users, while allowing read access.

**Non-Goals:**
- Product CRUD implementation (handled separately).
- Nested sub-categories (flat category structure for this iteration).

## Decisions

- **Database Entity Relationship**: `Category` will be mapped with fields (`id`, `name`, `description`). Deletion protection will check if products are attached before deletion.
- **API Endpoints**: RESTful design under `/api/v1/categories`:
  - `GET /api/v1/categories` (list all categories)
  - `GET /api/v1/categories/{id}` (get category by id)
  - `POST /api/v1/categories` (create category, admin only)
  - `PUT /api/v1/categories/{id}` (update category, admin only)
  - `DELETE /api/v1/categories/{id}` (delete category, admin only)

## Risks / Trade-offs

- [Referential integrity on category removal] → Mitigation: Prevent deletion when products are attached, ensuring referential integrity.
