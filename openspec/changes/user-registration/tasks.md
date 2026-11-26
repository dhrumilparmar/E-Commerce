# Tasks

## 1. Project Scaffolding

- [x] 1.1 Initialize a Spring Boot 3 project (Java 21) with dependencies: Spring Web, Spring Data JPA, Spring Security, Spring Validation, PostgreSQL Driver. Verify the project compiles with `./mvnw compile` (or `./gradlew build`).
- [x] 1.2 Configure `application.properties` (or `application.yml`) with PostgreSQL datasource, JPA/Hibernate settings (`ddl-auto=update`), and server port. Verify the application starts and connects to the database with `./mvnw spring-boot:run`.
- [x] 1.3 Create the package structure: `controller`, `service`, `repository`, `model`, `dto`, `exception`, `config`. Verify packages exist with the expected directory layout.

## 2. Entity and Repository

- [x] 2.1 Create the `User` JPA entity with fields: `id` (UUID, auto-generated), `name`, `email` (unique), `phoneNumber` (unique), `password`, `role` (default `"User"`), `createdAt`, `updatedAt`. Use `@PrePersist`/`@PreUpdate` for timestamps. Verify by starting the app and confirming the `users` table is created in PostgreSQL with the correct columns and unique constraints.
- [x] 2.2 Create the `UserRepository` interface extending `JpaRepository<User, UUID>` with methods `existsByEmail(String email)` and `existsByPhoneNumber(String phoneNumber)`. Verify by writing a repository integration test that saves a user and confirms `existsByEmail` returns true.

## 3. DTO and Validation

- [x] 3.1 Create `RegistrationRequest` DTO with fields: `name` (`@NotBlank`), `email` (`@NotBlank`, `@Email`), `phoneNumber` (`@NotBlank`), `password` (`@NotBlank`), `confirmPassword` (`@NotBlank`). Verify by writing a unit test that validates a valid request passes and an invalid one (missing name) fails Jakarta validation.
- [x] 3.2 Create a custom `@PasswordMatch` class-level constraint annotation and its `PasswordMatchValidator` that checks `password.equals(confirmPassword)`. Verify by writing a unit test that a `RegistrationRequest` with mismatched passwords fails validation with the expected message.
- [x] 3.3 Create `RegistrationResponse` DTO with fields: `id`, `name`, `email`, `phoneNumber`, `role`. Verify it compiles and does not include a password field.

## 4. Service Layer

- [x] 4.1 Create `UserService` with a `register(RegistrationRequest)` method that: checks email uniqueness (throws `DuplicateResourceException` if exists), checks phone uniqueness (throws `DuplicateResourceException` if exists), hashes the password with `PasswordEncoder`, builds and saves the `User` entity, and returns a `RegistrationResponse`. Verify by writing a unit test (mocking repository and password encoder) that a valid registration returns the expected response with the default role "User".
- [x] 4.2 Write unit tests for duplicate-email and duplicate-phone scenarios in `UserService`, verifying that `DuplicateResourceException` is thrown with the correct message for each.

## 5. Exception Handling

- [x] 5.1 Create `DuplicateResourceException` (extends `RuntimeException`) with a field name and message. Verify the class compiles.
- [x] 5.2 Create `GlobalExceptionHandler` (`@RestControllerAdvice`) handling: `MethodArgumentNotValidException` → HTTP 400 with `{ status, message, errors }`, `DuplicateResourceException` → HTTP 409 with `{ status, message, errors }`, and a generic `Exception` fallback → HTTP 500. Verify by writing a test that a `MethodArgumentNotValidException` produces the expected JSON structure.
- [x] 5.3 Create the `ErrorResponse` DTO with fields: `status` (int), `message` (String), `errors` (List of field-error details). Verify it serializes to the expected JSON format.

## 6. Security Configuration

- [x] 6.1 Create `SecurityConfig` with a `SecurityFilterChain` bean that permits unauthenticated access to `POST /api/v1/users/register`, disables CSRF, and sets session management to stateless. Declare a `PasswordEncoder` bean returning `BCryptPasswordEncoder`. Verify by starting the app and confirming a POST to `/api/v1/users/register` does not return 401/403.

## 7. Controller

- [x] 7.1 Create `UserController` with `POST /api/v1/users/register` that accepts `@Valid @RequestBody RegistrationRequest`, calls `UserService.register()`, and returns HTTP 201 with `RegistrationResponse`. Verify by writing an integration test: POST a valid registration JSON, assert HTTP 201 and response body contains id, name, email, phoneNumber, role but no password.
- [x] 7.2 Write integration tests for error scenarios: missing required field → 400, invalid email → 400, password mismatch → 400, duplicate email → 409, duplicate phone → 409. Verify each returns the standardized error JSON structure.

## 8. End-to-End Verification

- [x] 8.1 Run the full test suite (`./mvnw test` or `./gradlew test`) and verify all tests pass. Fix any failures.
- [x] 8.2 Start the application and manually test with curl or an HTTP client: register a user (expect 201), register with the same email (expect 409), register with missing fields (expect 400), register with mismatched passwords (expect 400). Verify responses match the spec scenarios.
