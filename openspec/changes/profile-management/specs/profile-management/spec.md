# Spec Delta

## Purpose

Allows authenticated users to view their profile details and update their display name.

## ADDED Requirements

### Requirement: View profile returns user details
The system SHALL return the authenticated user's Name, Email, and Phone Number when a GET request is made to `/api/v1/users/profile`.

#### Scenario: Successful profile retrieval
- **WHEN** an authenticated user sends a GET request to `/api/v1/users/profile` with a valid JWT
- **THEN** the system returns HTTP 200 with a JSON body containing the user's name, email, and phone number

#### Scenario: Unauthenticated profile retrieval
- **WHEN** a client sends a GET request to `/api/v1/users/profile` without a valid JWT
- **THEN** the system returns HTTP 401

### Requirement: Update profile accepts name change
The system SHALL accept a new Name via a PUT request to `/api/v1/users/profile` and persist it to the database for the authenticated user.

#### Scenario: Successful name update
- **WHEN** an authenticated user sends a PUT request to `/api/v1/users/profile` with a valid name
- **THEN** the system updates the user's name in the database and returns HTTP 200 with the updated profile (name, email, phone number)

#### Scenario: Unauthenticated profile update
- **WHEN** a client sends a PUT request to `/api/v1/users/profile` without a valid JWT
- **THEN** the system returns HTTP 401

### Requirement: Name field is required and validated
The system SHALL reject a profile update if the Name field is blank or missing, returning a validation error.

#### Scenario: Missing name
- **WHEN** an authenticated user sends a PUT request to `/api/v1/users/profile` with a blank or missing name
- **THEN** the system returns HTTP 400 with a standardized error response identifying the validation failure

### Requirement: Email and phone number are read-only
The system SHALL NOT allow modification of Email or Phone Number through the profile update endpoint. Only the Name field is mutable.

#### Scenario: Attempt to change email
- **WHEN** an authenticated user sends a PUT request to `/api/v1/users/profile` including an email field
- **THEN** the system ignores the email field and only updates the name

#### Scenario: Attempt to change phone number
- **WHEN** an authenticated user sends a PUT request to `/api/v1/users/profile` including a phone number field
- **THEN** the system ignores the phone number field and only updates the name

### Requirement: Updated profile is reflected immediately
After a successful name update, the system SHALL return the updated profile data in the response so the client can reflect the change without a separate GET request.

#### Scenario: Response contains updated name
- **WHEN** an authenticated user successfully updates their name
- **THEN** the response body contains the new name along with the unchanged email and phone number
