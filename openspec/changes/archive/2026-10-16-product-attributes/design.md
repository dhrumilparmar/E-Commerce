# Design

## Context

See proposal.md for motivation. Building upon the core product catalog capability, products need structured attribute fields (brand, color, size) to support filtering.

## Goals / Non-Goals

**Goals:**
- Expand `Product` entity and DTOs with attribute fields (`brand`, `color`, `size`).
- Update creation, update, and response payloads to handle product attributes.

**Non-Goals:**
- Dynamic user-defined attribute schemas (static structured attributes: brand, color, size for this iteration).

## Decisions

- **Data Model**: Add `brand` (String), `color` (String), and `size` (String) fields directly to the `Product` entity and corresponding DTOs.
- **API Mapping**: Update request and response DTOs for products to include attribute fields.

## Risks / Trade-offs

- [Attribute search performance] → Mitigation: Add database indexes on attribute columns if filtering performance requires it.
