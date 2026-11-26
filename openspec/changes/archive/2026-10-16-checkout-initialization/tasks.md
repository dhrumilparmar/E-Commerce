# Tasks

## 1. Cart Locking and Redis State Management

- [x] 1.1 Implement cart locking mechanism in Redis to prevent modifications during checkout and verify unit tests confirm modification rejection on locked carts.
- [x] 1.2 Implement cart unlocking logic for error/rollback scenarios and verify carts can be successfully unlocked.

## 2. Inventory Service Integration & Stock Verification

- [x] 2.1 Implement synchronous client call to Inventory & Stock Management Service for cart SKUs and quantities, verifying successful stock checks.
- [x] 2.2 Implement out-of-stock handling that halts checkout, releases the cart lock, and returns out-of-stock item details to the user, verified by unit/integration tests.

## 3. Checkout Session Initialization & REST Endpoint

- [x] 3.1 Implement checkout initialization endpoint (`/api/checkout/init` or equivalent) that orchestrates locking, inventory validation, and checkout session generation, verified by integration tests.
- [x] 3.2 Add comprehensive unit and integration test suite covering successful checkout initialization and failure edge cases.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.
