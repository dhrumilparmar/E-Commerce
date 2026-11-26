## Description: As a user, I want to filter products dynamically by multiple combinations of size, color, brand, and price, so that I can quickly find what I am looking for.

## Acceptance criteria

- The GET endpoint accepts optional query parameters (e.g., ?brand=Nike&color=Red&minPrice=50).

- The filtering logic is implemented strictly using Spring Data JPA Specifications to dynamically construct the SQL query based on which parameters are present.

- Multiple filters applied simultaneously use an AND operation, while multiple values for the same filter (e.g., ?color=Red,Blue) use an IN operation.

- Pagination remains fully functional while filters are applied.