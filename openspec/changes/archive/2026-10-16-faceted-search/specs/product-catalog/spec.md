# Spec Delta

## Purpose

Provides faceted search and dynamic filtering capabilities for products using Spring Data JPA Specifications.

## ADDED Requirements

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
