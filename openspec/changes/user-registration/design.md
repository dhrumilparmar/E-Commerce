# Design

## Context

Greenfield Spring Boot 3 service with no existing code. See proposal.md for motivation. The tech stack is defined in `openspec/config.yaml`: Java 21, Spring Boot, Spring Data JPA with PostgreSQL, Spring Security (BCrypt), Jakarta Bean Validation, and global `@RestControllerAdvice` error handling.

## Goals / Non-Goals

**Goals:**
- Implement a clean layered architecture (Controller → Service → Repository) for user registration.
- Enforce all validation rules from the spec at both the application and database levels.
- Produce a standardized JSON error response structure usable by all future endpoints.

**Non-Goals:**
- Login, authentication, or JWT token issuance — those are separate capabilities.
- Email or phone number verification (OTP/link confirmation).
- Password strength policies beyond basic non-blank — not in the current acceptance criteria.
- Admin-facing user management (list, update, delete users).

## Decisions

### 1. Layered package structure

**Decision**: Organize code into `controller`, `service`, `repository`, `model`, `dto`, `exception`, and `config` packages under a single base package.

**Rationale**: Standard Spring Boot convention. Keeps responsibilities clear and is the expected layout for a team-maintained service.

**Alternative considered**: Hexagonal / ports-and-adapters. Rejected as over-engineering for a single-entity CRUD service at this stage.

### 2. Separate request DTO from entity

**Decision**: Use a `RegistrationRequest` DTO with Jakarta validation annotations (`@NotBlank`, `@Email`, `@Size`). The `confirmPassword` field lives only on the DTO, never on the entity.

**Rationale**: Decouples API contract from persistence model. Prevents accidental exposure of internal fields (e.g., hashed password, id) in the request. Validation annotations on the DTO give immediate 400 responses before any service logic runs.

**Alternative considered**: Validate directly on the entity. Rejected because the entity would need to carry `confirmPassword`, which has no persistence meaning.

### 3. Password match validation as a custom validator

**Decision**: Implement a custom Jakarta Bean Validation constraint (`@PasswordMatch`) at the class level on `RegistrationRequest` so password-match checking is handled by the validation framework alongside other field validations.

**Rationale**: Keeps all request validation in one place and lets the global exception handler report it uniformly. Avoids scattering if/else checks in the service layer.

**Alternative considered**: Check in the service method. Simpler but splits validation across two layers.

### 4. Global exception handler for standardized responses

**Decision**: A single `@RestControllerAdvice` class handles `MethodArgumentNotValidException` (bean validation failures), a custom `DuplicateResourceException` (email/phone conflicts), and a generic fallback.

**Rationale**: The spec and config both require standardized JSON error responses. Centralizing this avoids repetition across future endpoints. The response body follows a structure: `{ status, message, errors: [...] }`.

**Alternative considered**: Return `ResponseEntity` with error details from each controller method. Rejected for consistency and DRY.

### 5. Duplicate detection strategy

**Decision**: Check email and phone uniqueness via `existsByEmail` / `existsByPhoneNumber` repository queries in the service layer *before* persisting, and rely on database unique constraints as a safety net.

**Rationale**: Application-level checks give clear, user-friendly error messages. Database constraints protect against race conditions. If a `DataIntegrityViolationException` escapes (concurrent insert), the global handler converts it to the same 409 response.

**Alternative considered**: Rely solely on database constraints and catch exceptions. Rejected because translating raw constraint-violation messages into field-specific user errors is fragile and database-dependent.

### 6. BCrypt via Spring Security's PasswordEncoder

**Decision**: Declare a `PasswordEncoder` bean (`BCryptPasswordEncoder`) in a configuration class. Inject it into the service to hash passwords.

**Rationale**: Spring Security's `BCryptPasswordEncoder` is the standard, audited implementation. Configuring it as a bean makes it testable and swappable.

### 7. Database schema

**Decision**: A single `users` table with columns: `id` (UUID, PK), `name`, `email` (unique), `phone_number` (unique), `password` (hashed), `role` (default `'User'`), `created_at`, `updated_at`.

**Rationale**: Matches the entity model 1:1. UUID avoids sequential-ID enumeration. Timestamps support auditability.

**Alternative considered**: Auto-increment bigint for id. Simpler but exposes ordering information.

### 8. Spring Security HTTP configuration

**Decision**: Configure Spring Security to permit all requests to `/api/v1/users/register` without authentication. Disable CSRF (stateless REST API).

**Rationale**: Registration is inherently unauthenticated. CSRF protection is unnecessary for a stateless JWT-based API. Other endpoints can be locked down when authentication is added later.

## Risks / Trade-offs

- **Race condition on duplicate check** → The application-level check and database unique constraint together provide eventual consistency. Under extreme concurrency, the user sees a generic conflict error from the constraint violation handler rather than a field-specific message. Acceptable for registration traffic.
- **No email/phone verification** → Accounts can be created with unverified contact information. This is explicitly out of scope but should be addressed in a follow-up capability.
- **UUID primary key performance** → UUIDs are larger than bigints and can cause index fragmentation. Acceptable at the expected scale of a user table; can switch to UUIDv7 (time-ordered) later if needed.
