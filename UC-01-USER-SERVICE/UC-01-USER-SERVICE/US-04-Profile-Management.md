## Description: As an authenticated user, I want to change my account password, so that I can maintain my account security.

## Acceptance Criteria:

- The profile settings include a password change section.

- The form requires Current Password, New Password, and Confirm New Password.

- The system validates that the Current Password is correct.

- The system verifies that New Password and Confirm New Password match.

- Upon success, the new password is hashed, saved, and the user remains logged in (or is prompted to log in again, depending on security policy).