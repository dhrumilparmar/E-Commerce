# Spec Delta

## Purpose

Allows authenticated users to change their account password by verifying their current password and providing a new one.

## ADDED Requirements

### Requirement: Current password must be verified before accepting a change
The system SHALL reject a password change request if the provided current password does not match the stored password hash.

#### Scenario: Correct current password
- **WHEN** an authenticated user sends a PUT request to `/api/v1/users/profile/password` with a current password that matches the stored hash
- **THEN** the system proceeds with the password change

#### Scenario: Incorrect current password
- **WHEN** an authenticated user sends a PUT request to `/api/v1/users/profile/password` with a current password that does not match the stored hash
- **THEN** the system returns HTTP 401 with a standardized error response indicating the current password is incorrect

### Requirement: New password and confirm password must match
The system SHALL reject a password change request if the new password and confirm new password fields do not match.

#### Scenario: Matching new passwords
- **WHEN** an authenticated user provides a new password and confirm new password that are identical
- **THEN** the system proceeds with the password change

#### Scenario: Mismatched new passwords
- **WHEN** an authenticated user provides a new password and confirm new password that differ
- **THEN** the system returns HTTP 400 with a standardized error response indicating the passwords do not match

### Requirement: All password fields are required
The system SHALL reject a password change request if any of the three fields (current password, new password, confirm new password) is blank or missing.

#### Scenario: Missing current password
- **WHEN** an authenticated user sends a password change request without a current password
- **THEN** the system returns HTTP 400 with a standardized error response identifying the missing field

#### Scenario: Missing new password
- **WHEN** an authenticated user sends a password change request without a new password
- **THEN** the system returns HTTP 400 with a standardized error response identifying the missing field

#### Scenario: Missing confirm new password
- **WHEN** an authenticated user sends a password change request without a confirm new password
- **THEN** the system returns HTTP 400 with a standardized error response identifying the missing field

### Requirement: New password is hashed and persisted
The system SHALL hash the new password with BCrypt and persist it to the database, replacing the previous password hash.

#### Scenario: Successful password change
- **WHEN** an authenticated user provides a correct current password and matching new passwords
- **THEN** the system hashes the new password, saves it to the database, and returns HTTP 200 with a success message

#### Scenario: Old password no longer works after change
- **WHEN** a user changes their password and then attempts to log in with the old password
- **THEN** the system rejects the login attempt

### Requirement: User remains logged in after password change
The system SHALL NOT invalidate the user's current JWT after a successful password change. The user's session continues without interruption.

#### Scenario: JWT remains valid after password change
- **WHEN** an authenticated user successfully changes their password
- **THEN** subsequent requests using the same JWT continue to succeed

### Requirement: Password change requires authentication
The system SHALL reject password change requests from unauthenticated clients.

#### Scenario: Unauthenticated password change attempt
- **WHEN** a client sends a PUT request to `/api/v1/users/profile/password` without a valid JWT
- **THEN** the system returns HTTP 401
