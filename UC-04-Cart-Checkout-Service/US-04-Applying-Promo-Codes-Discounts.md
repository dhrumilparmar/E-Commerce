## Description: As a user, I want to apply a promotional code to my active cart, so that I can receive a discount on my overall purchase.

## Acceptance criteria
- An endpoint is exposed allowing the user to submit a promo code string.

- The system validates the promo code for existence, expiration date, and minimum cart value requirements.

- If valid, the system calculates the discount_amount (flat rate or percentage) and subtracts it to produce a final_total.

- The applied promo code string and discount_amount are saved in the Redis cart state.

- If invalid, the system rejects the request with a specific error message and leaves the totals unchanged.