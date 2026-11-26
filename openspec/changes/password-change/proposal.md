# Proposal

## Why

Authenticated users have no way to change their password. Without this capability, a user who suspects their password is compromised must contact an administrator. A self-service password change is a basic account-security feature that should exist alongside profile management.

## What Changes

- Add a REST API endpoint (`PUT /api/v1/users/profile/password`) that accepts Current Password, New Password, and Confirm New Password.
- Validate that the Current Password matches the stored BCrypt hash before allowing the change.
- Validate that New Password and Confirm New Password match.
- Hash the new password with BCrypt and persist it to the database.
- On success, return HTTP 200. The user's existing JWT remains valid (no forced re-login) — consistent with the current stateless JWT design that has no token revocation.
- On failure, return standardized error responses: HTTP 400 for validation errors (missing fields, password mismatch), HTTP 401 for incorrect current password.

## Capabilities

### New Capabilities
- `password-change`: Covers validating the current password, confirming the new password, hashing, and persisting the updated password for the authenticated user.

### Modified Capabilities
_(none — no archived specs exist yet)_

## Impact

- **API**: One new endpoint `PUT /api/v1/users/profile/password`. Protected — requires JWT authentication.
- **Security**: No changes to `SecurityConfig` permit lists; the endpoint defaults to requiring authentication. The current password must be verified before accepting a new one to prevent unauthorized changes if a session token is stolen.
- **Existing code**: Reuses the `User` entity, `UserRepository`, `PasswordEncoder` bean, JWT authentication filter, and `GlobalExceptionHandler` from prior changes. Adds methods to `UserService` (or `AuthService`, per design).
- **Dependencies**: No new library dependencies.
