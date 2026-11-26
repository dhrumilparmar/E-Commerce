# Proposal

## Why

Users can register but cannot authenticate. Without login, there is no way to identify returning users or authorize access to protected features. This is the immediate next step after registration to make the platform usable.

## What Changes

- Add a REST API endpoint (`POST /api/v1/auth/login`) that accepts email and password credentials.
- Validate credentials against the stored user record and BCrypt-hashed password.
- On successful authentication, generate a JWT containing the user's id, email, and role, and return it in the response.
- On failed authentication (wrong email or wrong password), return a generic "Invalid email or password" error to prevent user enumeration.
- **BREAKING**: Update the Spring Security filter chain to validate JWT tokens on protected endpoints and set the security context from the token claims.

## Capabilities

### New Capabilities
- `user-login`: Covers credential-based authentication via the login endpoint, JWT token generation, and authentication failure handling.

### Modified Capabilities
_(none — no archived specs exist yet)_

## Impact

- **API**: New public `POST /api/v1/auth/login` endpoint. No authentication required for this endpoint.
- **Security**: Spring Security filter chain gains a JWT authentication filter that reads the `Authorization: Bearer <token>` header on all requests. The existing permit-all on `/api/v1/users/register` is preserved; `/api/v1/auth/login` is also permitted without authentication.
- **Dependencies**: Adds `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, and `jjwt-jackson` (JJWT library) for JWT creation and validation.
- **Configuration**: New properties for JWT secret key and token expiration time in `application.properties`.
- **Existing code**: Modifies `SecurityConfig` to add the JWT filter and update the permit list. The `User` entity and `UserRepository` from the registration change are consumed but not structurally modified.
