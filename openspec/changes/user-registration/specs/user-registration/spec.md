# Spec Delta

## Purpose

Allows new visitors to create an account by providing their personal details and credentials, enabling access to the e-commerce platform.

## ADDED Requirements

### Requirement: Registration accepts required fields
The system SHALL accept Name, Email, Phone Number, Password, and Confirm Password as required fields for user registration.

#### Scenario: All required fields provided
- **WHEN** a client sends a POST request to `/api/v1/users/register` with valid name, email, phone number, password, and confirm password
- **THEN** the system creates the user account and returns HTTP 201 with the created user details (excluding password)

#### Scenario: Missing required field
- **WHEN** a client sends a POST request to `/api/v1/users/register` with one or more required fields missing
- **THEN** the system returns HTTP 400 with a JSON error response identifying the missing fields

### Requirement: Email format validation
The system SHALL validate that the Email field conforms to a standard email format.

#### Scenario: Invalid email format
- **WHEN** a client submits a registration with an email that does not match a valid email pattern
- **THEN** the system returns HTTP 400 with an error message indicating the email format is invalid

#### Scenario: Valid email format
- **WHEN** a client submits a registration with a correctly formatted email
- **THEN** the system accepts the email and proceeds with registration

### Requirement: Email uniqueness
The system SHALL reject registration if the provided email already exists in the database.

#### Scenario: Duplicate email
- **WHEN** a client submits a registration with an email that is already associated with an existing account
- **THEN** the system returns HTTP 409 with an error message indicating the email is already registered

#### Scenario: Unique email
- **WHEN** a client submits a registration with an email not present in the database
- **THEN** the system accepts the email and proceeds with registration

### Requirement: Phone number uniqueness
The system SHALL reject registration if the provided phone number already exists in the database.

#### Scenario: Duplicate phone number
- **WHEN** a client submits a registration with a phone number that is already associated with an existing account
- **THEN** the system returns HTTP 409 with an error message indicating the phone number is already registered

#### Scenario: Unique phone number
- **WHEN** a client submits a registration with a phone number not present in the database
- **THEN** the system accepts the phone number and proceeds with registration

### Requirement: Password confirmation match
The system SHALL verify that the Password and Confirm Password fields match exactly before processing the registration.

#### Scenario: Passwords match
- **WHEN** a client submits a registration where the password and confirm password fields are identical
- **THEN** the system accepts the password and proceeds with registration

#### Scenario: Passwords do not match
- **WHEN** a client submits a registration where the password and confirm password fields differ
- **THEN** the system returns HTTP 400 with an error message indicating the passwords do not match

### Requirement: Password hashing
The system SHALL hash the password using BCrypt before storing it. The plain-text password MUST NOT be persisted.

#### Scenario: Password stored securely
- **WHEN** a user account is created successfully
- **THEN** the stored password is a BCrypt hash and the original plain-text password is not present in the database

### Requirement: Default role assignment
The system SHALL assign the role "User" to every newly created account.

#### Scenario: New user receives default role
- **WHEN** a user account is created successfully
- **THEN** the account has the role "User" assigned without the client specifying a role

### Requirement: Standardized error responses
The system SHALL return all validation and conflict errors as standardized JSON responses.

#### Scenario: Validation error response format
- **WHEN** a registration request fails validation
- **THEN** the system returns a JSON body containing an error code, a human-readable message, and field-level error details

#### Scenario: Successful registration response format
- **WHEN** a registration request succeeds
- **THEN** the system returns HTTP 201 with a JSON body containing the user's id, name, email, phone number, and role — but not the password
