# admin-role Specification

## Purpose
Defines administrative role support, role initialization, shared authentication gateway access for admins, JWT role claims, and self-profile update permissions for administrator accounts.

## Requirements

### Requirement: Database supports User and Admin roles
The system SHALL support two distinct user roles, "User" and "Admin", stored in the database and user entity model.

#### Scenario: User registration defaults to User role
- **WHEN** a new user registers via the registration endpoint
- **THEN** the user is assigned the "User" role by default

#### Scenario: Admin role storage and identification
- **WHEN** a user account is configured or seeded with the "Admin" role
- **THEN** the database and user entity correctly persist and identify the "Admin" role

### Requirement: Admin authentication via shared gateway
The system SHALL allow Admin users to authenticate through the same login endpoint (`POST /api/v1/auth/login`) used by standard users.

#### Scenario: Admin successful login
- **WHEN** an Admin submits valid email and password credentials to `/api/v1/auth/login`
- **THEN** the system returns HTTP 200 with a valid JWT access token

### Requirement: JWT token passes Admin role claim
The system SHALL include the user's role ("User" or "Admin") as a claim within the generated JWT token passed to frontend and backend services.

#### Scenario: JWT contains Admin role claim
- **WHEN** an Admin successfully logs in
- **THEN** the issued JWT contains a role claim indicating "Admin"

#### Scenario: JWT contains User role claim
- **WHEN** a standard User successfully logs in
- **THEN** the issued JWT contains a role claim indicating "User"

### Requirement: Admin self-management access
The system SHALL grant Admin users full access to update their own name and password through the profile and password management endpoints.

#### Scenario: Admin updates own profile name
- **WHEN** an authenticated Admin sends a request to update their own name
- **THEN** the system successfully updates the name and returns HTTP 200

#### Scenario: Admin updates own password
- **WHEN** an authenticated Admin sends a request to update their own password with correct current password confirmation
- **THEN** the system successfully updates the password and returns HTTP 200
