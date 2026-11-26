# Tasks

## 1. Data Model & Role Support

- [x] 1.1 Update `User` entity and repository to support role persistence (`role` string field defaulting to `"User"` and supporting `"Admin"`), and verify compilation and unit tests pass.
- [x] 1.2 Add database schema support or entity mapping for the role attribute and verify JPA schema generation succeeds.

## 2. Admin Initialization & Seeding

- [x] 2.1 Implement `AdminInitializer` component (implementing `CommandLineRunner`) to automatically seed a default administrator account on application startup if none exists, and verify application startup logs confirm admin seeding.
- [x] 2.2 Add unit and integration tests for `AdminInitializer` to verify duplicate prevention and correct credential/role assignment.

## 3. JWT Role Claim Integration

- [x] 3.1 Update `JwtService` token generation logic to include the user's role claim (`role`) in the signed JWT payload, and verify unit tests confirm tokens contain correct role claims.
- [x] 3.2 Update `JwtAuthenticationFilter` / authentication handling to extract and expose the role claim correctly in the security context.

## 4. Authentication & Self-Management Verification

- [x] 4.1 Verify admin authentication via `POST /api/v1/auth/login` successfully authenticates admin credentials and returns a JWT containing the `"Admin"` role claim.
- [x] 4.2 Verify admin users can access profile management endpoints to successfully update their own name and password.

## 5. Integration Testing & Verification

- [x] 5.1 Run the complete test suite ensuring user registration, standard login, admin initialization, admin login with JWT role claims, and profile updates all pass successfully.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied (`openspec archive change admin-role`).
- Verify the archived specs in `openspec/specs/admin-role/spec.md`.
