# Design

## Context

See proposal.md for motivation. Building on product CRUD, public users need paginated access to the product catalog without authentication requirements.

## Goals / Non-Goals

**Goals:**
- Expose a public GET endpoint for products supporting Spring Data `Pageable` (`page`, `size`).
- Return response structure containing content items and pagination metadata (total items, total pages, current page).

**Non-Goals:**
- Complex faceted search filters (basic pagination and listing).

## Decisions

- **Pagination API**: Use Spring Data `Pageable` in `ProductRepository` and `ProductService`, returning a custom paged DTO containing total items, total pages, and current page.
- **Security**: Permit unauthenticated access to the public product listing endpoint.

## Risks / Trade-offs

- [Large offset performance] → Mitigation: Standard Spring Data pagination (limit/offset via `Pageable`), sufficient for initial requirements.
