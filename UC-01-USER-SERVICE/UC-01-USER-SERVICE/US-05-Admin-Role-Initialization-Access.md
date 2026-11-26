## Description: As an admin, I want to log in with an administrative role that inherits all standard user capabilities, so that I can manage my own profile while being recognized by the system for future admin-specific features.

## Acceptance Criteria:

- The database supports two distinct roles: "User" and "Admin".

- An Admin can log in through the same authentication gateway as a standard user.

- An Admin has full access to update their own name and password.

- The authentication token successfully passes the "Admin" role claim to the frontend and backend for future authorization checks.