# promo-codes Specification

## Purpose

Provides promotional code validation, discount calculation, and Redis cart state persistence for applying percentage or flat-rate discounts to user carts.

## Requirements

### Requirement: Promotional code validation
The system SHALL validate submitted promo codes for existence, expiration date, and minimum cart value requirements.

#### Scenario: Valid promo code applied successfully
- **WHEN** user submits a valid promo code matching an active, unexpired coupon with cart subtotal meeting the minimum cart value
- **THEN** system successfully applies the promo code and returns the updated cart with calculated discount

#### Scenario: Non-existent promo code rejected
- **WHEN** user submits a promo code that does not exist in the database
- **THEN** system throws a ResourceNotFoundException and leaves cart totals unchanged

#### Scenario: Expired promo code rejected
- **WHEN** user submits a promo code whose expiration date has passed
- **THEN** system throws an IllegalArgumentException and leaves cart totals unchanged

#### Scenario: Minimum cart value not met rejected
- **WHEN** user submits a promo code where the cart subtotal is less than the required minimum cart value
- **THEN** system throws an IllegalArgumentException and leaves cart totals unchanged

### Requirement: Discount calculation and persistence
The system SHALL calculate flat-rate or percentage discount amounts, subtract them from the subtotal to produce a final total, and persist the applied promo code in Redis cart state.

#### Scenario: Percentage discount calculation
- **WHEN** a percentage discount promo code is applied
- **THEN** system calculates the discount amount as a percentage of the subtotal, subtracts it, recalculates tax, and saves the applied code and discount in Redis
