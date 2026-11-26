# Design

## Context

See proposal.md - Why.

## Goals / Non-Goals

**Goals:**
- Implement PromoCode model, repository, and service entities.
- Extend Cart service and controller to support promo code validation, discount calculation, and Redis persistence.
- Add robust service layer integration tests verifying discount application and validation errors.

**Non-Goals:**
- Dynamic multi-coupon stacking (single promo code per cart for now).

## Decisions

- **PromoCode Entity & Repository**: Introduce a JPA entity `PromoCode` with fields (`code`, `discountType` [PERCENTAGE/FLAT], `discountValue`, `minCartValue`, `expirationDate`, `active`) and a Spring Data JPA repository `PromoCodeRepository`.
- **Cart Extension**: Add `promoCode` and `discountAmount` fields to `Cart`. Update totals calculation to subtract discount from subtotal before computing tax and gross total.
- **Service Integration**: Implement `applyPromoCode(String userId, String code)` in `CartService` with validation against expiration, minimum cart value, and existence.

## Risks / Trade-offs

- [Negative Totals Risk] → Ensure discount does not exceed subtotal (discount <= subtotal).
- [Redis Sync] → Ensure updated cart including promo code and discount is correctly serialized and stored in Redis.
