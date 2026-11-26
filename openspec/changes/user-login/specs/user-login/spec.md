# Spec Delta

## Purpose

Authenticates registered users via email and password credentials, issuing a JWT that identifies the user and their role for subsequent requests.

## ADDED Requirements

### Requirement: Login accepts email and password
The system SHALL accept Email and Password as required fields for login via `POST /api/v1/auth/login`.

#### Scenario: Successful login
- **WHEN** a client sends a POST request to `/api/v1/auth/login` with a valid email and matching password
- **THEN** the system returns HTTP 200 with a JSON body containing a JWT access token

#### Scenario: Missing credentials
- **WHEN** a client sends a POST request to `/api/v1/auth/login` with email or password missing
- **THEN** the system returns HTTP 400 with a JSON error response identifying the missing fields

### Requirement: Credential validation against stored records
The system SHALL validate the provided password against the BCrypt-hashed password stored for the user identified by the given email.

#### Scenario: Correct password
- **WHEN** a client submits login credentials where the email exists and the password matches the stored hash
- **THEN** the system authenticates the user and proceeds to generate a token

#### Scenario: Incorrect password
- **WHEN** a client submits login credentials where the email exists but the password does not match the stored hash
- **THEN** the system rejects the authentication attempt

### Requirement: Generic error on invalid credentials
The system SHALL return the same error message "Invalid email or password" for both a non-existent email and an incorrect password. The response MUST NOT indicate which field was wrong.

#### Scenario: Non-existent email
- **WHEN** a client submits login credentials with an email that does not exist in the database
- **THEN** the system returns HTTP 401 with the message "Invalid email or password"

#### Scenario: Wrong password
- **WHEN** a client submits login credentials with a valid email but incorrect password
- **THEN** the system returns HTTP 401 with the message "Invalid email or password"

### Requirement: JWT token generation on successful login
Upon successful authentication, the system SHALL generate a signed JWT containing the user's id, email, and role. The token MUST have a configurable expiration time.

#### Scenario: Token contains expected claims
- **WHEN** a user successfully logs in
- **THEN** the returned JWT contains claims for the user's id, email, and role, and is signed with the server's secret key

#### Scenario: Token has expiration
- **WHEN** a user successfully logs in
- **THEN** the returned JWT has an expiration time set according to the configured duration

### Requirement: JWT authentication filter on protected endpoints
The system SHALL validate the JWT from the `Authorization: Bearer <token>` header on every request to protected endpoints and set the authenticated user in the security context.

#### Scenario: Valid token grants access
- **WHEN** a client sends a request to a protected endpoint with a valid, non-expired JWT in the Authorization header
- **THEN** the system authenticates the request and allows access

#### Scenario: Missing token denies access
- **WHEN** a client sends a request to a protected endpoint without an Authorization header
- **THEN** the system returns HTTP 401

#### Scenario: Expired token denies access
- **WHEN** a client sends a request to a protected endpoint with an expired JWT
- **THEN** the system returns HTTP 401

#### Scenario: Malformed token denies access
- **WHEN** a client sends a request to a protected endpoint with an invalid or tampered JWT
- **THEN** the system returns HTTP 401

### Requirement: Public endpoints remain accessible without authentication
The login endpoint (`/api/v1/auth/login`) and registration endpoint (`/api/v1/users/register`) MUST remain accessible without a JWT.

#### Scenario: Login endpoint is public
- **WHEN** a client sends a POST request to `/api/v1/auth/login` without an Authorization header
- **THEN** the system processes the request normally without requiring authentication

#### Scenario: Registration endpoint remains public
- **WHEN** a client sends a POST request to `/api/v1/users/register` without an Authorization header
- **THEN** the system processes the request normally without requiring authentication
