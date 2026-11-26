# Proposal

## Why

Users need to browse active products page by page so that large catalogs can be navigated efficiently without slowing down the application.

## What Changes

- Add a public GET endpoint for fetching all active products with pagination support (`?page=0&size=20`).
- Include pagination metadata in the API response (total items, total pages, current page).

## Capabilities

### New Capabilities
- `product-catalog`: Covers public paginated product browsing and pagination metadata.

### Modified Capabilities
_(none)_

## Impact

- **API**: New public GET endpoint under `/api/v1/products` supporting pagination parameters (`page`, `size`) and returning paged metadata.
