# Tasks

## 1. Promo Code Entity and Repository

- [x] 1.1 Create `PromoCode` model entity with fields code, discountType, discountValue, minCartValue, expirationDate, active, verified by compilation.
- [x] 1.2 Create `PromoCodeRepository` interface extending JpaRepository, verified by repository injection test.

## 2. Cart Model and Service Extension

- [x] 2.1 Update `Cart` model to include `promoCode` and `discountAmount` fields, verified by compilation.
- [x] 2.2 Update `CartService` to implement `applyPromoCode` with validation (existence, expiration, min cart value) and discount calculation (flat/percentage), verified by service integration tests.
- [x] 2.3 Add `applyPromoCode` endpoint to `CartController`, verified by controller/service integration test.

## 3. Integration Testing and Verification

- [x] 3.1 Implement service layer integration tests in `CartServiceIntegrationTest` covering promo code application, expiration, minimum cart value checks, and discount calculations, verified by running `mvn test -Dtest=CartServiceIntegrationTest`.

## Workflow follow-up

- Archive the change after verification.
