## Description: As a user, I want to see an accurate breakdown of my cart's subtotal and taxes, so that I know exactly how much my items cost before any discounts.

## Acceptance criteria
- The service dynamically calculates a subtotal by multiplying the base price of each item by its quantity.

- A tax calculation engine applies configured tax percentages to generate a tax_amount.

- The cart API response payload strictly includes subtotal, tax_amount, and gross_total.

- The totals recalculate automatically whenever an item is added, updated, or removed.