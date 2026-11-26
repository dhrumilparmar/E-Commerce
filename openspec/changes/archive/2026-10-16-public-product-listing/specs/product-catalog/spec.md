# Spec Delta

## Purpose

Provides paginated public product browsing so users can navigate large catalogs efficiently.

## ADDED Requirements

### Requirement: Public Paginated Product Listing
The system SHALL provide a public GET endpoint allowing users to fetch active products with page and size parameters and pagination metadata.

#### Scenario: User fetches paginated products successfully
- **WHEN** a user sends a GET request to `/api/v1/products?page=0&size=20`
- **THEN** the system returns a paginated list of products with 200 OK along with total items, total pages, and current page metadata
