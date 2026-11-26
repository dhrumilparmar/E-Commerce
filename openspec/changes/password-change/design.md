# Design

## Context

The `user-registration` change establishes a `User` entity with a BCrypt-hashed password, `UserRepository`, and `UserController` at `/api/v1/users`. The `user-login` change adds JWT authentication with a `JwtAuthenticationFilter` that sets the authenticated user's email in the `SecurityContext`. The `profile-management` change adds profile endpoints at `/api/v1/users/profile` and establishes the pattern of resolving the current user from `SecurityContext` via `UserRepository.findByEmail()`. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**
- Add a password change endpoint that verifies the current password before accepting a new one.
- Reuse the existing `PasswordEncoder` bean for both verification and hashing.
- Follow the established pattern of resolving the authenticated user from `SecurityContext`.

**Non-Goals:**
- Password strength/complexity validation (not in the acceptance criteria; can be added later).
- Forced logout or JWT invalidation after password change (no token revocation mechanism exists).
- Password reset via email (forgot password flow).
- Password history enforcement (preventing reuse of previous passwords).

## Decisions

### 1. Add password change endpoint to existing UserController

**Decision**: Add `PUT /api/v1/users/profile/password` to `UserController`, nesting it under the profile path since it is a profile-scoped security action.

**Rationale**: Password change is a user-scoped operation on the authenticated user's own account. Placing it under `/profile/password` groups it with other profile operations and avoids creating a new controller for a single endpoint.

**Alternative considered**: `PUT /api/v1/users/password` or `POST /api/v1/users/change-password`. Rejected because the profile prefix aligns with how the profile-management endpoints are organized and keeps user-scoped mutations together.

### 2. Dedicated ChangePasswordRequest DTO

**Decision**: Create a `ChangePasswordRequest` DTO with three fields: `currentPassword`, `newPassword`, `confirmNewPassword` — all annotated with `@NotBlank`.

**Rationale**: Jakarta Bean Validation handles field-presence checks automatically, producing standardized 400 responses via the existing `GlobalExceptionHandler`. The confirm-password match check is a cross-field validation that must happen in the service layer (not a single-field annotation).

**Alternative considered**: Use a custom `@PasswordsMatch` annotation for cross-field validation. Rejected as over-engineering for a single two-field comparison — a service-layer check with a clear error message is simpler and easier to test.

### 3. Password verification and update in UserService

**Decision**: Add a `changePassword(String email, ChangePasswordRequest request)` method to `UserService`. The method: (1) loads the user via `findByEmail()`, (2) verifies `currentPassword` against the stored hash using `PasswordEncoder.matches()`, (3) checks `newPassword` equals `confirmNewPassword`, (4) encodes the new password with `PasswordEncoder.encode()`, (5) saves the user.

**Rationale**: Keeping password logic in `UserService` follows the established layered architecture. The verification order (current password first, then match check) gives a clear error for each failure mode.

**Alternative considered**: Add a dedicated `PasswordService`. Rejected because the operation is tightly coupled to the `User` entity and `UserService` already handles user mutations.

### 4. Use HTTP 401 for incorrect current password

**Decision**: Return HTTP 401 Unauthorized when the current password is wrong, and HTTP 400 Bad Request when the new passwords don't match.

**Rationale**: The current password is an authentication credential — supplying the wrong one is an authentication failure (401). Mismatched new passwords are a validation error (400). This distinction maps to standard HTTP semantics and makes client-side error handling unambiguous.

**Alternative considered**: Use 400 for both. Rejected because conflating authentication failure with validation error loses semantic meaning.

### 5. Create a BadCredentialsException for wrong current password

**Decision**: Throw a custom `InvalidPasswordException` (or reuse Spring Security's `BadCredentialsException`) when the current password doesn't match. Handle it in `GlobalExceptionHandler` to return 401 with the standardized JSON format.

**Rationale**: The existing exception handler infrastructure already maps exceptions to standardized responses. Adding one handler keeps the pattern consistent.

**Alternative considered**: Return 403 Forbidden. Rejected — 403 means "authenticated but not authorized," while this case is an authentication check within an already-authenticated context. 401 better signals "prove your identity."

## Risks / Trade-offs

- **No password complexity rules** → The current design accepts any non-blank password. If complexity rules are needed later, they can be added as a custom validator on `newPassword` without changing the API contract.
- **No rate limiting on password attempts** → An attacker with a stolen JWT could brute-force the current password. Mitigation: this is an authenticated endpoint, so the attacker already needs a valid JWT. Rate limiting can be added at the API gateway or filter level later.
- **JWT stays valid after password change** → If the old password was compromised, the attacker's existing JWT (if any) remains valid until expiry. This is a conscious trade-off documented in the user-login design — adding token revocation would require session state, contradicting the stateless JWT approach.
