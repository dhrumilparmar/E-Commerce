# Design

## Context

See proposal.md for motivation. The inventory management feature requires persistent storage for stock levels mapped to product SKUs, transactional safety for stock updates, and fast retrieval endpoints.

## Goals / Non-Goals

**Goals:**
- Provide a robust `Inventory` JPA entity mapped to a PostgreSQL table storing SKU, available quantity, and low stock threshold.
- Implement transactional service methods for setting/updating stock and high-performance read methods for querying stock by SKU.
- Expose secure REST endpoints protected with Admin role requirements for stock modification and standard read permissions for stock querying.

**Non-Goals:**
- Automated stock deduction on order placement (out of scope for initial stock initialization and querying).
- Advanced multi-warehouse location tracking.

## Decisions

- **Database Entity & Repository**: Use Spring Data JPA `InventoryRepository` with unique index on SKU for fast lookups.
- **API Endpoints**: Provide `/api/v1/inventory/{sku}` for querying and `/api/v1/inventory` for initialization/updates, aligned with REST conventions.

## Risks / Trade-offs

- [Concurrency during stock updates] → Mitigation: Use `@Transactional` and optimistic locking / unique constraints on SKU.
