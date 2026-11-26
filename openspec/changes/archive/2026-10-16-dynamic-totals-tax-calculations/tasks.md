# Tasks

## 1. Cart Model & Totals Calculation Logic

- [x] 1.1 Update `Cart` model to include `subtotal`, `taxAmount` (or `tax_amount`), and `grossTotal` fields and update calculations in `CartService`. Verify compilation and unit tests.
- [x] 1.2 Implement tax calculation engine applying configured tax rate (e.g. 10%) to subtotal, and verify calculation accuracy via service integration tests.

## 2. API Response & Recalculation Integration

- [x] 2.1 Ensure `CartController` responses strictly include subtotal, tax_amount, and gross_total in the JSON payload, and verify via integration tests.
- [x] 2.2 Verify automatic recalculation of subtotal, tax_amount, and gross_total when items are added, updated, or removed, and verify via integration tests.

## Workflow follow-up

- Archive the change after implementation and verification are complete.
