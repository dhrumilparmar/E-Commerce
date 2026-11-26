# Proposal

## Why
Users need the ability to apply promotional codes to their active carts to receive flat-rate or percentage discounts on their overall purchase, with proper validation and Redis persistence.

## What Changes
- Expose an endpoint allowing users to submit a promo code string.
- Validate promo codes for existence, expiration date, and minimum cart value requirements.
- Calculate discount amounts (flat rate or percentage) and subtract them to produce a final total.
- Save the applied promo code string and discount amount in the Redis cart state.
- Reject invalid promo code requests with specific error messages while leaving cart totals unchanged.

## Capabilities

### New Capabilities
- `promo-codes`: Promotional code validation, discount calculation, and Redis cart state persistence.

### Modified Capabilities
- `cart-management`: Extended to support promo code application, discount calculation, and final total representation.

## Impact
- Cart API endpoints and controller (`CartController`)
- Cart service logic (`CartService`)
- New PromoCode model, repository, and service entities
- Unit and integration tests for discount calculations and error handling
