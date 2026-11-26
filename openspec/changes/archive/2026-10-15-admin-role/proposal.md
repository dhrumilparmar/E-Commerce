# Proposal

## Why

The platform needs administrative capabilities to allow privileged users (Admins) to manage their accounts while being recognized with proper role claims for future authorization and management features. Currently, roles are limited to standard users during registration.

## What Changes

- Support two distinct roles in the user data model and database: "User" and "Admin".
- Provide a mechanism for Admin role initialization (e.g., data migration, initial seed script, or role assignment during bootstrap).
- Ensure Admins can authenticate through the same login gateway (`POST /api/v1/auth/login`) as standard users.
- Include the "Admin" role claim in the generated JWT authentication token passed to frontend and backend services.
- Ensure Admins have full access to update their own name and password via profile management endpoints, maintaining identical self-management capabilities as standard users.

## Capabilities

### New Capabilities
- `admin-role`: Covers admin role definition, role initialization/seeding, admin authentication through the shared login gateway, JWT token role claims for administrators, and self-profile management access for admin users.

### Modified Capabilities
_(none — new capability introduced for admin role initialization, authentication access, token claims, and self-management)_

## Impact

- **Database**: User entity/table updated to support "Admin" role value alongside "User".
- **Authentication / JWT**: JWT generation service updated to include user role claims ("User" or "Admin") in the token payload.
- **Security / RBAC**: Security configuration updated to recognize admin roles and ensure admins have access to their profile update endpoints.
- **Initialization**: Bootstrap logic or database migration script to seed initial admin credentials/role.
