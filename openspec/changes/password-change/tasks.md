# Tasks

## 1. DTO

- [x] 1.1 Create `ChangePasswordRequest` DTO with fields `currentPassword` (String, `@NotBlank`), `newPassword` (String, `@NotBlank`), and `confirmNewPassword` (String, `@NotBlank`). Verify by writing a unit test that a valid request passes validation and requests with any blank field fail.

## 2. Exception Handling

- [x] 2.1 Create `InvalidPasswordException` extending `RuntimeException`. Add a handler in `GlobalExceptionHandler` that returns HTTP 401 with `{ status: 401, message: "<message>", errors: [] }`. Verify by writing a test that the handler produces the expected JSON response with HTTP 401.

## 3. Service Layer

- [x] 3.1 Add a `changePassword(String email, ChangePasswordRequest request)` method to `UserService`. The method loads the user via `findByEmail()`, throws `ResourceNotFoundException` if not found, verifies `currentPassword` against the stored hash using `PasswordEncoder.matches()` (throws `InvalidPasswordException` if wrong), checks `newPassword` equals `confirmNewPassword` (throws `IllegalArgumentException` or returns a 400 if mismatched), encodes the new password with `PasswordEncoder.encode()`, and saves the user. Verify by writing unit tests (mocking the repository and encoder) covering: successful change, incorrect current password throws `InvalidPasswordException`, mismatched new passwords returns an error, and non-existent user throws `ResourceNotFoundException`.

## 4. Service Layer — Mismatched Password Handling

- [x] 4.1 Add a handler in `GlobalExceptionHandler` for the mismatched-passwords case (e.g., `PasswordMismatchException` or `IllegalArgumentException`) that returns HTTP 400 with `{ status: 400, message: "New password and confirm password do not match", errors: [] }`. Verify by writing a test that the handler produces the expected response.

## 5. Controller

- [x] 5.1 Add `PUT /api/v1/users/profile/password` endpoint to `UserController` that accepts `@Valid @RequestBody ChangePasswordRequest`, extracts the authenticated user's email from `SecurityContextHolder`, calls `UserService.changePassword(email, request)`, and returns HTTP 200 with `{ message: "Password changed successfully" }`. Verify by writing an integration test: register a user, log in, then PUT `/api/v1/users/profile/password` with correct current password and matching new passwords — assert HTTP 200 and success message.
- [x] 5.2 Write integration tests for error scenarios: PUT without JWT → 401, PUT with incorrect current password → 401 with error message, PUT with mismatched new passwords → 400 with error message, PUT with blank fields → 400 with validation errors. Verify all pass.

## 6. Post-Change Verification

- [x] 6.1 Write an integration test that after a successful password change, login with the old password fails and login with the new password succeeds. Verify the test passes.
- [x] 6.2 Write an integration test confirming the JWT used to change the password remains valid for subsequent authenticated requests (e.g., GET `/api/v1/users/profile` still returns 200). Verify the test passes.

## 7. End-to-End Verification

- [x] 7.1 Run the full test suite (`./mvnw test` or `./gradlew test`) and verify all tests pass, including user-registration, user-login, and profile-management tests (no regressions). Fix any failures.
- [x] 7.2 Start the application and manually test with curl: register a user, log in to get a JWT, PUT password change with correct current and matching new passwords (expect 200), attempt login with old password (expect 401), login with new password (expect 200 + new JWT), PUT password change without JWT (expect 401), PUT with wrong current password (expect 401), PUT with mismatched new passwords (expect 400), PUT with blank fields (expect 400). Verify responses match the spec scenarios.
