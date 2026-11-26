## Description: As a user, I want to browse products page by page, so that I can navigate large catalogs without the application slowing down.

## Acceptance criteria

- A public GET endpoint allows fetching all active products.

- The endpoint accepts page and size parameters (e.g., ?page=0&size=20).

- The response includes pagination metadata (total items, total pages, current page).