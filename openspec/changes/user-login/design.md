# Design

## Context

The user-registration change establishes a Spring Boot 3 service with a `User` entity (UUID id, name, email, phone, BCrypt-hashed password, role), `UserRepository`, `PasswordEncoder` bean, and a `SecurityConfig` that permits `/api/v1/users/register`. See proposal.md for motivation. The config specifies JWT (Stateless) as the authentication mechanism and BCrypt for password hashing.

## Goals / Non-Goals

**Goals:**
- Add a login endpoint that authenticates via email/password and returns a signed JWT.
- Add a JWT authentication filter to the Spring Security chain to protect all other endpoints.
- Keep the error surface opaque — never reveal whether an email exists or a password was wrong.

**Non-Goals:**
- Refresh tokens or token revocation — single access token is sufficient for now.
- Role-based access control (RBAC) enforcement on specific endpoints — the JWT carries the role claim, but per-endpoint authorization is a separate capability.
- OAuth2, social login, or multi-factor authentication.
- Account lockout after failed attempts.

## Decisions

### 1. Separate AuthController from UserController

**Decision**: Create an `AuthController` mapped to `/api/v1/auth` with a `POST /login` endpoint, rather than adding login to `UserController`.

**Rationale**: Authentication is a distinct concern from user CRUD. Separating controllers keeps each focused and makes the API structure clear (`/auth/*` for authentication, `/users/*` for user management).

**Alternative considered**: Add `POST /api/v1/users/login` to `UserController`. Rejected because it conflates identity management with session management.

### 2. AuthService delegates to UserRepository and PasswordEncoder

**Decision**: `AuthService.authenticate(LoginRequest)` loads the user by email via `UserRepository.findByEmail()`, compares passwords via `PasswordEncoder.matches()`, and on success delegates to `JwtService` for token generation. On failure (user not found or password mismatch), it throws an `InvalidCredentialsException`.

**Rationale**: Keeps the service layer thin. The generic exception prevents leaking which field failed. Spring Security's `AuthenticationManager` is an alternative but adds unnecessary abstraction for a single credential source.

**Alternative considered**: Implement a custom `AuthenticationProvider` and wire it through Spring Security's `AuthenticationManager`. Rejected as over-engineering — the project has a single credential source (email+password against a single users table), so the indirection adds complexity without benefit.

### 3. JWT implementation with JJWT library

**Decision**: Use `io.jsonwebtoken:jjwt` (version 0.12.x) for JWT creation and parsing. A `JwtService` class encapsulates all JWT operations: `generateToken(User)`, `extractClaims(String token)`, `isTokenValid(String token)`.

**Rationale**: JJWT is the most widely used JWT library in the Java ecosystem, well-maintained, and supports HMAC-SHA signing. Encapsulating in `JwtService` makes it testable and swappable.

**Alternative considered**: `com.auth0:java-jwt`. Similar capability but JJWT has broader Spring Boot community adoption.

### 4. HMAC-SHA256 signing with a configurable secret

**Decision**: Sign JWTs with HMAC-SHA256 (`HS256`). The secret key is configured via `app.jwt.secret` in `application.properties` and must be at least 256 bits (32 bytes). Token expiration is configured via `app.jwt.expiration-ms`.

**Rationale**: HS256 is simple, fast, and appropriate for a single-service architecture where the same service creates and validates tokens. Asymmetric keys (RS256) are warranted when multiple services need to validate tokens independently — not the case here.

**Alternative considered**: RS256 with a public/private keypair. Rejected for single-service simplicity; can be revisited when the platform grows to multiple services.

### 5. JWT authentication filter as a OncePerRequestFilter

**Decision**: Implement `JwtAuthenticationFilter` extending `OncePerRequestFilter`. On each request, it reads the `Authorization: Bearer <token>` header, validates the token via `JwtService`, loads the user from `UserRepository`, builds a `UsernamePasswordAuthenticationToken`, and sets it in the `SecurityContextHolder`. If no token is present or the token is invalid, the filter passes the request through without setting authentication (letting Spring Security's default deny handle it).

**Rationale**: `OncePerRequestFilter` guarantees the filter runs exactly once per request. Not throwing from the filter on missing/invalid tokens allows public endpoints to pass through naturally.

**Alternative considered**: Use Spring Security's built-in `BearerTokenAuthenticationFilter` from the OAuth2 Resource Server module. Rejected because it pulls in the `spring-boot-starter-oauth2-resource-server` dependency and its opinionated configuration, which is heavier than needed for a simple HMAC JWT.

### 6. SecurityConfig modifications

**Decision**: Register `JwtAuthenticationFilter` before `UsernamePasswordAuthenticationFilter` in the filter chain. Add `/api/v1/auth/login` to the permit list alongside `/api/v1/users/register`. All other endpoints require authentication.

**Rationale**: The JWT filter must run first to set the security context from the token before other authentication filters. The permit list is explicit so new endpoints default to requiring authentication.

### 7. Login response DTO

**Decision**: `LoginResponse` contains a single field: `token` (the JWT string). No user details are returned — the client extracts claims from the JWT if needed.

**Rationale**: Keeps the response minimal. Including user details would duplicate information already in the token and creates a second source of truth. Clients can decode the JWT payload (it's base64, not encrypted) to read the user's id, email, and role.

**Alternative considered**: Return `{ token, user: { id, name, email, role } }`. Simpler for the frontend but redundant with the JWT claims.

## Risks / Trade-offs

- **Secret key management** → The JWT secret is stored in `application.properties`, which is acceptable for development but must be externalized (environment variable or secrets manager) before production. A misconfigured or weak secret compromises all tokens.
- **No token revocation** → Tokens remain valid until they expire. If a user's account is compromised, there is no way to invalidate existing tokens. Acceptable for now; can add a token blacklist or short expiration + refresh tokens later.
- **Single signing algorithm** → HS256 with a shared secret means the secret must be protected on the server. In a multi-service architecture, a leaked secret allows any service to forge tokens. Mitigated by the current single-service scope.
- **User enumeration timing** → `PasswordEncoder.matches()` is deliberately slow (BCrypt), but a request for a non-existent email skips the hash comparison, making it faster. Mitigating this perfectly requires a dummy hash comparison on user-not-found, which adds complexity. Acceptable risk for this stage; can be addressed later if needed.
