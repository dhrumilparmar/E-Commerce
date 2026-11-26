# cart-totals Specification

## Purpose
Provides dynamic subtotal calculation, tax calculation engine, and gross total computation for shopping carts to ensure precise pricing display before checkout.

## Requirements

### Requirement: Dynamic Subtotal Calculation
The system SHALL dynamically calculate a cart subtotal by multiplying the base price of each item by its quantity and summing the results.

#### Scenario: Successful subtotal calculation
- **WHEN** items with base prices and quantities are present in the cart
- **THEN** the cart response includes the correct subtotal

### Requirement: Tax Calculation Engine
The system SHALL apply configured tax percentages to the cart subtotal to compute the exact tax amount.

#### Scenario: Successful tax calculation
- **WHEN** the cart subtotal is evaluated with an active tax percentage configured
- **THEN** the cart response includes the correct tax_amount

### Requirement: Gross Total and Response Inclusion
The system SHALL strictly include subtotal, tax_amount, and gross_total in the cart API response payload.

#### Scenario: Cart response contains required financial fields
- **WHEN** any cart API endpoint retrieves the cart
- **THEN** the response payload includes subtotal, tax_amount, and gross_total

### Requirement: Automatic Totals Recalculation
The system SHALL automatically recalculate subtotal, tax_amount, and gross_total whenever an item is added, updated, or removed.

#### Scenario: Totals recalculation on cart modification
- **WHEN** an item is added, updated, or removed from the cart
- **THEN** the cart totals are instantly recalculated and persisted
