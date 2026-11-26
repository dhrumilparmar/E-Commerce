# Tasks

## 1. Dependencies and Configuration

- [x] 1.1 Add JJWT dependencies (`jjwt-api`, `jjwt-impl`, `jjwt-jackson` version 0.12.x) to the project build file. Verify the project compiles with `./mvnw compile` (or `./gradlew build`).
- [x] 1.2 Add `app.jwt.secret` (a Base64-encoded 256-bit key) and `app.jwt.expiration-ms` (e.g., `3600000` for 1 hour) properties to `application.properties`. Verify the application starts without property-resolution errors.
- [x] 1.3 Add `findByEmail(String email)` method returning `Optional<User>` to `UserRepository`. Verify by writing a repository integration test that saves a user and confirms `findByEmail` returns the correct user.

## 2. JWT Service

- [x] 2.1 Create `JwtService` with methods: `generateToken(User)` that builds a JWT with claims `sub` (user id), `email`, `role`, signed with HS256 using the configured secret and expiration; `extractClaims(String token)` that parses and returns all claims; `isTokenValid(String token)` that returns true if the token is parseable and not expired. Inject `app.jwt.secret` and `app.jwt.expiration-ms` via `@Value`. Verify by writing unit tests that: a generated token can be parsed back to its claims (id, email, role match), an expired token (generated with 0ms expiration) is invalid, and a tampered token throws an exception.

## 3. Authentication Service and Exception

- [x] 3.1 Create `InvalidCredentialsException` extending `RuntimeException` with a default message of "Invalid email or password". Verify the class compiles.
- [x] 3.2 Create `AuthService` with method `authenticate(LoginRequest)` that: loads the user via `UserRepository.findByEmail()`, compares the password via `PasswordEncoder.matches()`, throws `InvalidCredentialsException` if the user is not found or the password does not match, and on success calls `JwtService.generateToken(user)` and returns a `LoginResponse` containing the token. Verify by writing unit tests (mocking repository, password encoder, and JWT service) covering: successful login returns a token, non-existent email throws `InvalidCredentialsException`, wrong password throws `InvalidCredentialsException`.

## 4. DTOs

- [x] 4.1 Create `LoginRequest` DTO with fields `email` (`@NotBlank`, `@Email`) and `password` (`@NotBlank`). Verify by writing a unit test that a valid request passes validation and a request with missing email fails.
- [x] 4.2 Create `LoginResponse` DTO with a single field `token` (String). Verify it compiles and serializes to `{ "token": "..." }`.

## 5. Exception Handler Update

- [x] 5.1 Add a handler for `InvalidCredentialsException` to the existing `GlobalExceptionHandler` that returns HTTP 401 with `{ status: 401, message: "Invalid email or password", errors: [] }`. Verify by writing a test that throwing `InvalidCredentialsException` produces the expected JSON response with HTTP 401.

## 6. JWT Authentication Filter

- [x] 6.1 Create `JwtAuthenticationFilter` extending `OncePerRequestFilter` that: reads the `Authorization` header, extracts the Bearer token, validates it via `JwtService`, loads the user from `UserRepository` by the email claim, builds a `UsernamePasswordAuthenticationToken` with the user's authorities, and sets it in `SecurityContextHolder`. If no token is present or validation fails, the filter passes the request through without setting authentication. Verify by writing unit tests that: a request with a valid token sets authentication in the context, a request without a token passes through with no authentication set, a request with an invalid token passes through with no authentication set.

## 7. Security Configuration Update

- [x] 7.1 Update `SecurityConfig` to: register `JwtAuthenticationFilter` before `UsernamePasswordAuthenticationFilter` in the filter chain, add `/api/v1/auth/login` to the permit list, and keep `/api/v1/users/register` permitted. Verify the application starts and a POST to `/api/v1/auth/login` does not return 401/403.

## 8. Controller

- [x] 8.1 Create `AuthController` mapped to `/api/v1/auth` with a `POST /login` endpoint that accepts `@Valid @RequestBody LoginRequest`, calls `AuthService.authenticate()`, and returns HTTP 200 with `LoginResponse`. Verify by writing an integration test: register a user, then POST valid login credentials, assert HTTP 200 and response body contains a non-empty `token` field.
- [x] 8.2 Write integration tests for login error scenarios: missing email → 400, missing password → 400, non-existent email → 401 with "Invalid email or password", wrong password → 401 with "Invalid email or password". Verify each returns the standardized error JSON structure.

## 9. JWT Filter Integration Tests

- [x] 9.1 Write integration tests for JWT-protected endpoints: request with a valid token receives HTTP 200 (or the endpoint's normal response), request without a token receives HTTP 401, request with an expired token receives HTTP 401, request with a malformed token receives HTTP 401. Verify all pass.
- [x] 9.2 Write integration tests confirming public endpoints remain accessible: POST `/api/v1/auth/login` without Authorization header is processed normally, POST `/api/v1/users/register` without Authorization header is processed normally. Verify all pass.

## 10. End-to-End Verification

- [x] 10.1 Run the full test suite (`./mvnw test` or `./gradlew test`) and verify all tests pass, including user-registration tests (no regressions). Fix any failures.
- [x] 10.2 Start the application and manually test with curl: register a user, login with correct credentials (expect 200 + token), login with wrong password (expect 401 + "Invalid email or password"), login with non-existent email (expect 401 + same message), access a protected endpoint with the token (expect success), access without token (expect 401). Verify responses match the spec scenarios.
