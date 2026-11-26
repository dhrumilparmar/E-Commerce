# Proposal

## Why

Registered users have no way to view or update their profile information after sign-up. Adding a profile endpoint lets authenticated users see their current details and correct their display name without requiring admin intervention.

## What Changes

- Add a REST API endpoint (`GET /api/v1/users/profile`) that returns the authenticated user's Name, Email, and Phone Number.
- Add a REST API endpoint (`PUT /api/v1/users/profile`) that accepts and persists a new Name for the authenticated user. Email and Phone Number are read-only and rejected if included in the update payload.
- Both endpoints require a valid JWT in the `Authorization: Bearer <token>` header; unauthenticated requests receive HTTP 401.
- The response reflects the updated Name immediately after a successful update.

## Capabilities

### New Capabilities
- `profile-management`: Covers viewing the authenticated user's profile and updating the user's display name.

### Modified Capabilities
_(none — no archived specs exist yet)_

## Impact

- **API**: Two new endpoints under `/api/v1/users/profile` (GET and PUT). Both are protected — they require JWT authentication established by the `user-login` change.
- **Security**: No changes to `SecurityConfig` permit lists; these endpoints default to requiring authentication, which is the desired behavior.
- **Existing code**: Reuses the `User` entity, `UserRepository`, and JWT authentication filter from the `user-registration` and `user-login` changes. No structural modifications to those components.
- **Dependencies**: No new library dependencies.
