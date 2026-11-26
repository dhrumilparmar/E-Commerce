# Design

## Context

See proposal.md for motivation. Real-time stock deduction requires concurrency safety during checkout order confirmation.

## Goals / Non-Goals

**Goals:**
- Add `@Version` field to `Inventory` entity for optimistic locking.
- Implement `deductStock` service method handling batch stock deduction with transaction rollback on insufficient quantity.
- Expose deduction REST endpoint (`POST /api/v1/inventory/deduct`).

**Non-Goals:**
- Distributed locking across multiple microservices (single relational database transaction scope).

## Decisions

- **Optimistic Locking**: Use JPA `@Version` annotation on `Inventory` to detect concurrent modifications and throw `ObjectOptimisticLockingFailureException` or handle custom retry/rollback.
- **Batch Processing**: Accept list of item requests `{sku, quantity}` and validate all items before mutating inventory.

## Risks / Trade-offs

- [Concurrent updates causing optimistic lock exceptions] → Mitigation: Ensure transactions are short-lived and properly annotated with `@Transactional`.
