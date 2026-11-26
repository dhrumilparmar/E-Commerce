# Design

## Context

The user service has established user registration (`user-registration`), login (`user-login`), and profile management (`profile-management`) supporting a `User` entity with a `role` field, BCrypt password encoding, and JWT generation. See proposal.md for motivation. This design outlines how admin role support, initialization, JWT role claim propagation, and admin self-management are implemented.

## Goals / Non-Goals

**Goals:**
- Support two distinct roles (`"User"` and `"Admin"`) in the user model and database.
- Provide automated initialization / seeding of an initial admin user on application startup.
- Ensure authentication via `POST /api/v1/auth/login` correctly authenticates admin users and issues a JWT containing the `"Admin"` role claim.
- Verify that admin users retain full self-update capabilities for their own name and password.

**Non-Goals:**
- Complex RBAC permission enforcement on admin-only administrative endpoints (e.g., managing other users).
- Admin dashboard UI or administrative management API endpoints.
- OAuth2 or external identity provider integration.

## Decisions

### 1. Role Representation in User Entity and Database

**Decision**: Store role as a string field (`role`) on the `User` entity, defaulting to `"User"` during registration, with `"Admin"` as the privileged role value.

**Rationale**: Maintains simplicity and compatibility with existing JWT claims and database schema from registration and login changes.

**Alternative considered**: Use a Java `Enum` (`Role.USER`, `Role.ADMIN`). While type-safe, string representation integrates seamlessly with JWT claims and JPA query parameters without requiring custom attribute converters.

### 2. Admin Initialization via CommandLineRunner

**Decision**: Implement an `AdminInitializer` component implementing `CommandLineRunner` that checks if an admin user exists (by email or role) on application startup, and if not, creates a default admin account with a secure default password (hashed via `PasswordEncoder`).

**Rationale**: Ensures the system always has an admin account ready for testing and administrative access without requiring manual database seeding scripts.

**Alternative considered**: Database migration script (Flyway/Liquibase). Rejected because the project uses simple JPA auto-ddl/in-memory/PostgreSQL setup without a migration framework configured yet.

### 3. JWT Role Claim Propagation

**Decision**: Update `JwtService.generateToken(User)` to explicitly include `role` in the JWT claims map (`claims.put("role", user.getRole())`).

**Rationale**: Fulfills the requirement that the authentication token successfully passes the "Admin" role claim to frontend and backend consumers for future authorization checks.

**Alternative considered**: Derive role from user database lookup on every request in `JwtAuthenticationFilter`. Rejected because storing the role in the signed JWT claims avoids unnecessary database roundtrips on authenticated requests.

### 4. Admin Self-Management Access

**Decision**: Rely on existing authenticated user context in profile update endpoints (`PUT /api/v1/users/profile` and password update), ensuring that admin users can update their own name and password identically to standard users.

**Rationale**: Admins need to manage their own personal profile data just like standard users, without being locked out or restricted by their elevated privilege level.

## Risks / Trade-offs

### Risks & Mitigations
- **Default Admin Credentials Risk** → The auto-initialized admin account uses default credentials. *Mitigation*: Document default credentials clearly and mandate password change upon first administrative login or deployment in production environments.
- **Role Tampering in JWT** → If the JWT secret key is weak, claims could theoretically be forged. *Mitigation*: Ensure robust secret key length and secure configuration.
