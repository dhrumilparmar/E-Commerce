# Proposal

## Why
Users need to see an accurate breakdown of their cart's subtotal, calculated taxes, and gross total dynamically whenever items are added, updated, or removed, ensuring full transparency before checkout.

## What Changes
- Implement dynamic subtotal calculation by multiplying base prices by item quantities.
- Implement a tax calculation engine applying configured tax percentages to produce a tax amount.
- Ensure cart API responses (`GET /api/cart/{id}`) strictly include subtotal, tax_amount, and gross_total.
- Recalculate totals automatically upon item addition, quantity updates, or item deletion.

## Capabilities

### New Capabilities
- `cart-totals`: Dynamic subtotal, tax calculation engine, and gross total calculation for shopping carts.

### Modified Capabilities
- `cart-management`: Extended to include subtotal, tax_amount, and gross_total in cart responses and calculations.

## Impact
- Cart API response payload (`Cart` model and `CartController`)
- Cart service logic (`CartService`)
- Unit and integration tests for cart totals and tax calculations
