# Design

## Context

See proposal.md for motivation. Scheduled background monitoring requires Spring `@Scheduled` tasks, an audit log entity/table (`InventoryAuditLog`), and alert dispatching logic.

## Goals / Non-Goals

**Goals:**
- Implement scheduled monitoring task for inventory and price fluctuations.
- Persist historical fluctuations to PostgreSQL audit logs.
- Trigger restock alerts when conditions are met.

**Non-Goals:**
- Complex external reporting dashboards; focus on DB audit logging and admin alert generation.

## Decisions

- **Spring `@Scheduled`**: Use Spring scheduling (`@EnableScheduling`, `@Scheduled`) to run periodic background checks.
- **Audit Logging Entity**: Create `InventoryAuditLog` entity capturing SKU, previous quantity, new quantity, price, timestamp, and action/event type.

## Risks / Trade-offs

- [Background thread concurrency/locking] → Mitigation: Ensure `@Transactional` boundaries are correctly placed on audit logging and monitoring runs.
