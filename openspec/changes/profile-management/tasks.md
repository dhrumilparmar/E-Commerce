# Tasks

## 1. DTOs

- [x] 1.1 Create `ProfileResponse` DTO with fields `name` (String), `email` (String), `phoneNumber` (String). Verify it compiles and serializes to `{ "name": "...", "email": "...", "phoneNumber": "..." }`.
- [x] 1.2 Create `UpdateProfileRequest` DTO with a single field `name` (String, annotated with `@NotBlank`). Verify by writing a unit test that a valid request passes validation and a request with a blank name fails.

## 2. Service Layer

- [x] 2.1 Add a `getProfile(String email)` method to `UserService` that loads the user via `UserRepository.findByEmail()`, throws `ResourceNotFoundException` (or an equivalent) if not found, and returns a `ProfileResponse` with name, email, and phone number. Verify by writing a unit test (mocking the repository) that: a valid email returns the correct `ProfileResponse`, and a non-existent email throws the exception.
- [x] 2.2 Add an `updateProfile(String email, UpdateProfileRequest request)` method to `UserService` that loads the user via `findByEmail()`, throws `ResourceNotFoundException` if not found, updates the name, saves the user, and returns a `ProfileResponse`. Verify by writing a unit test that: the user's name is updated and saved, the response contains the new name with unchanged email and phone, and a non-existent email throws the exception.

## 3. Exception Handling

- [x] 3.1 Create `ResourceNotFoundException` (if not already present) extending `RuntimeException`. Add a handler in `GlobalExceptionHandler` that returns HTTP 404 with `{ status: 404, message: "<message>", errors: [] }`. Verify by writing a test that the handler produces the expected JSON response with HTTP 404.

## 4. Controller

- [x] 4.1 Add `GET /profile` endpoint to `UserController` that extracts the authenticated user's email from `SecurityContextHolder`, calls `UserService.getProfile(email)`, and returns HTTP 200 with `ProfileResponse`. Verify by writing an integration test: register a user, log in, then GET `/api/v1/users/profile` with the JWT — assert HTTP 200 and response body contains the user's name, email, and phone number.
- [x] 4.2 Add `PUT /profile` endpoint to `UserController` that accepts `@Valid @RequestBody UpdateProfileRequest`, extracts the email from `SecurityContextHolder`, calls `UserService.updateProfile(email, request)`, and returns HTTP 200 with `ProfileResponse`. Verify by writing an integration test: register a user, log in, then PUT `/api/v1/users/profile` with `{ "name": "New Name" }` — assert HTTP 200 and response body reflects the updated name.
- [x] 4.3 Write integration tests for error scenarios: GET without JWT → 401/403, PUT without JWT → 401/403, PUT with blank name → 400 with standardized error response. Verify all pass.

## 5. Read-Only Field Tests

- [x] 5.1 Write integration tests confirming email and phone number are not modified by the update endpoint: PUT with `{ "name": "New Name", "email": "new@example.com", "phoneNumber": "9999999999" }`, then GET profile and assert email and phone number are unchanged from registration. Verify the test passes.

## 6. End-to-End Verification

- [x] 6.1 Run the full test suite (`./mvnw test` or `./gradlew test`) and verify all tests pass, including user-registration and user-login tests (no regressions). Fix any failures.
- [x] 6.2 Start the application and manually test with curl: register a user, log in to get a JWT, GET profile with the JWT (expect 200 + name/email/phone), PUT profile to update name (expect 200 + updated name), GET profile again (expect new name), PUT without JWT (expect 403), GET without JWT (expect 403), PUT with blank name (expect 400). Verify responses match the spec scenarios.
