## Description: As an admin, I want to initialize and query the stock levels for specific product SKUs, so that I have an accurate baseline of physical availability in the warehouse.

## Acceptance criteria
- A database table exists in PostgreSQL to track sku, available_quantity, and low_stock_threshold.

- Endpoints are provided to set the initial stock level for newly added products.

- Fast-read endpoints are available to query current stock levels by SKU.