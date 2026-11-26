# Design

## Context
See proposal.md for motivation. The cart service currently manages cart items and quantities in Redis and validates SKUs against the product catalog, but does not compute subtotal, tax_amount, or gross_total in the cart model or API responses.

## Goals / Non-Goals

**Goals:**
- Compute subtotal by multiplying product base price by item quantity.
- Compute tax amount using a configurable tax rate (e.g. 10% or default tax service).
- Compute gross total as subtotal + tax_amount.
- Update `Cart` model and JSON response payload to include subtotal, tax_amount, and gross_total.
- Ensure automatic recalculation upon add, update, and remove operations.

**Non-Goals:**
- Complex multi-region tiered tax jurisdiction engine (standard flat or configurable percentage tax calculation is sufficient for this scope).
- Discounts or coupon management.

## Decisions

- **Decision 1: Calculation placement in Cart model / Service layer**
  - *Choice*: Calculate subtotal, tax, and gross total dynamically within `Cart` or `CartService` using base prices retrieved from `ProductRepository`.
  - *Rationale*: Keeps pricing logic cohesive and ensures totals are always up-to-date in Redis cache and API responses.
- **Decision 2: Tax Percentage configuration**
  - *Choice*: Use a default constant tax percentage (e.g. 10.0% or 0.10) in `CartService` or configurable property.
  - *Rationale*: Simple, testable, and satisfies tax calculation requirements without external tax service dependency.

## Risks / Trade-offs

- [Price changes over time] Product base price changes in the catalog might differ from prices when items were added. 
  - *Mitigation*: Fetch current base price from product repository or store unit price at add time. For this service design, fetching current base price or calculating dynamically on retrieval/modification satisfies requirements.
