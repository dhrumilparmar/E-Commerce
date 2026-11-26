# Proposal

## Why

The system has no user management. Users need to register accounts with their name, email, phone number, and password to gain access to the e-commerce platform. This is the foundational capability that all other user-facing features depend on.

## What Changes

- Add a REST API endpoint (`POST /api/v1/users/register`) that accepts registration data and creates a new user account.
- Validate input: correct email format, email uniqueness, phone number uniqueness, password and confirm-password match.
- Hash passwords with BCrypt before storing.
- Assign the default role "User" to every new registration.
- Return standardized JSON responses for success and validation errors via `@RestControllerAdvice`.
- Enforce unique constraints on email and phone number at the database level.

## Capabilities

### New Capabilities
- `user-registration`: Covers user account creation via the registration endpoint, including input validation, password hashing, default role assignment, and duplicate detection.

### Modified Capabilities
_(none — greenfield project, no existing capabilities)_

## Impact

- **Database**: New `users` table (or equivalent) with columns for id, name, email, phone number, hashed password, role, and timestamps. Unique constraints on email and phone number.
- **API**: New public `POST /api/v1/users/register` endpoint. No authentication required for this endpoint.
- **Dependencies**: Spring Boot Starter Web, Spring Boot Starter Data JPA, Spring Boot Starter Validation, Spring Security (BCrypt password encoder), PostgreSQL driver.
