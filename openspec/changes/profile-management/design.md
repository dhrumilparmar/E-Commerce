# Design

## Context

The `user-registration` change establishes a `User` entity (UUID id, name, email, phone_number, password, role, created_at, updated_at), `UserRepository`, and a `UserController` at `/api/v1/users`. The `user-login` change adds JWT authentication with a `JwtAuthenticationFilter` that sets the authenticated user's email in the `SecurityContext`. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**
- Add GET and PUT endpoints for the authenticated user's profile under the existing `UserController`.
- Extract the authenticated user's identity from the JWT security context to scope queries to the current user.
- Ensure only the Name field is mutable; Email and Phone Number are returned but cannot be changed.

**Non-Goals:**
- Profile photo or avatar upload.
- Changing email or phone number (those require verification flows).
- Changing password (a separate change).
- Admin-level profile editing for other users.

## Decisions

### 1. Add profile endpoints to existing UserController

**Decision**: Add `GET /api/v1/users/profile` and `PUT /api/v1/users/profile` to the existing `UserController` rather than creating a new controller.

**Rationale**: Profile viewing and updating are user-scoped operations that belong alongside the existing user registration endpoint. A separate `ProfileController` would fragment a small resource across two controllers.

**Alternative considered**: Create a dedicated `ProfileController` at `/api/v1/profile`. Rejected because the profile is a view of the `User` resource, not a distinct resource.

### 2. Resolve current user from SecurityContext

**Decision**: Extract the authenticated user's email from `SecurityContextHolder.getContext().getAuthentication()` (set by `JwtAuthenticationFilter`) and look up the `User` via `UserRepository.findByEmail()`. Encapsulate this in a helper method in `UserService`.

**Rationale**: The JWT filter already sets the authentication principal with the user's email. Reusing this avoids passing user IDs in the URL (which would require authorization checks to prevent users from viewing/editing other profiles).

**Alternative considered**: Use `@PathVariable` with the user's ID (e.g., `/api/v1/users/{id}/profile`). Rejected because it introduces an authorization surface — every request would need to verify the path ID matches the JWT subject.

### 3. Separate ProfileResponse DTO

**Decision**: Create a `ProfileResponse` DTO with fields: `name`, `email`, `phoneNumber`. Return this from both GET and PUT endpoints.

**Rationale**: The response should not expose the password hash, role, or internal ID. A dedicated DTO keeps the API surface clean and decoupled from the entity.

**Alternative considered**: Reuse the `User` entity with `@JsonIgnore` on sensitive fields. Rejected because it couples the API contract to the entity's field annotations, which is fragile.

### 4. UpdateProfileRequest DTO with only name

**Decision**: Create an `UpdateProfileRequest` DTO containing a single field: `name` (annotated with `@NotBlank`). Any additional fields in the JSON body are ignored by Jackson's default deserialization behavior.

**Rationale**: Making the DTO accept only the mutable field is the simplest way to enforce the read-only constraint on email and phone number. The client cannot accidentally or maliciously change those fields because the DTO does not bind them.

**Alternative considered**: Accept a DTO with all fields and explicitly reject requests that include email or phone. Rejected because returning a 400 for ignored fields adds complexity without user benefit — the acceptance criteria say the fields are "read-only in this view," which aligns with silently ignoring them.

### 5. UserService handles profile logic

**Decision**: Add `getProfile(String email)` and `updateProfile(String email, UpdateProfileRequest request)` methods to the existing `UserService`. `getProfile` loads the user and maps to `ProfileResponse`. `updateProfile` loads the user, sets the new name, saves, and returns `ProfileResponse`.

**Rationale**: Keeping business logic in the service layer follows the established layered architecture. The methods are simple enough to belong in `UserService` rather than a separate `ProfileService`.

## Risks / Trade-offs

- **No `findByEmail` failure path exposed** → If the JWT is valid but the user was deleted between token issuance and the profile request, `findByEmail` returns empty. The service should throw an appropriate exception (e.g., `ResourceNotFoundException` with HTTP 404). This is an edge case but should be handled cleanly.
- **Name-only update is minimal** → The acceptance criteria explicitly scope this to name changes. Future profile fields (e.g., avatar, bio) will require extending the DTO and adding validation, but that is out of scope here.
