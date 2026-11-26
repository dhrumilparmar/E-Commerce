package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.ChangePasswordRequest;
import com.ecommerce.userservice.dto.ProfileResponse;
import com.ecommerce.userservice.dto.RegistrationRequest;
import com.ecommerce.userservice.dto.RegistrationResponse;
import com.ecommerce.userservice.dto.UpdateProfileRequest;
import com.ecommerce.userservice.exception.DuplicateResourceException;
import com.ecommerce.userservice.exception.InvalidPasswordException;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void testSuccessfulRegistration() {
        RegistrationRequest request = new RegistrationRequest(
                "John Doe", "john@example.com", "1234567890", "password123", "password123"
        );

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(request.getPhoneNumber())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("hashedPassword");

        User savedUser = new User(
                request.getName(), request.getEmail(), request.getPhoneNumber(), "hashedPassword", "User"
        );
        savedUser.setId(UUID.randomUUID());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        RegistrationResponse response = userService.register(request);

        assertNotNull(response);
        assertEquals("John Doe", response.getName());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("1234567890", response.getPhoneNumber());
        assertEquals("User", response.getRole());

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testDuplicateEmailThrowsException() {
        RegistrationRequest request = new RegistrationRequest(
                "John Doe", "john@example.com", "1234567890", "password123", "password123"
        );

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class, () -> {
            userService.register(request);
        });

        assertEquals("email", ex.getFieldName());
        assertTrue(ex.getMessage().contains("Email"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testDuplicatePhoneThrowsException() {
        RegistrationRequest request = new RegistrationRequest(
                "John Doe", "john@example.com", "1234567890", "password123", "password123"
        );

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByPhoneNumber(request.getPhoneNumber())).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class, () -> {
            userService.register(request);
        });

        assertEquals("phoneNumber", ex.getFieldName());
        assertTrue(ex.getMessage().contains("Phone number"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testGetProfileSuccess() {
        String email = "john@example.com";
        User user = new User("John Doe", email, "1234567890", "password", "User");
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.of(user));

        ProfileResponse response = userService.getProfile(email);

        assertNotNull(response);
        assertEquals("John Doe", response.getName());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("1234567890", response.getPhoneNumber());
    }

    @Test
    void testGetProfileNotFound() {
        String email = "missing@example.com";
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile(email));
    }

    @Test
    void testUpdateProfileSuccess() {
        String email = "john@example.com";
        User user = new User("John Doe", email, "1234567890", "password", "User");
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest("New Name");
        ProfileResponse response = userService.updateProfile(email, request);

        assertNotNull(response);
        assertEquals("New Name", response.getName());
        assertEquals(email, response.getEmail());
        assertEquals("1234567890", response.getPhoneNumber());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testUpdateProfileNotFound() {
        String email = "missing@example.com";
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.empty());

        UpdateProfileRequest request = new UpdateProfileRequest("New Name");
        assertThrows(ResourceNotFoundException.class, () -> userService.updateProfile(email, request));
    }

    @Test
    void testChangePasswordSuccess() {
        String email = "john@example.com";
        User user = new User("John Doe", email, "1234567890", "encodedOldPass", "User");
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOldPass")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");
        when(userRepository.save(any(User.class))).thenReturn(user);

        ChangePasswordRequest request = new ChangePasswordRequest("oldPass", "newPass", "newPass");
        assertDoesNotThrow(() -> userService.changePassword(email, request));
        assertEquals("encodedNewPass", user.getPassword());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testChangePasswordIncorrectCurrentPassword() {
        String email = "john@example.com";
        User user = new User("John Doe", email, "1234567890", "encodedOldPass", "User");
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "encodedOldPass")).thenReturn(false);

        ChangePasswordRequest request = new ChangePasswordRequest("wrongPass", "newPass", "newPass");
        assertThrows(InvalidPasswordException.class, () -> userService.changePassword(email, request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testChangePasswordMismatchedNewPasswords() {
        String email = "john@example.com";
        User user = new User("John Doe", email, "1234567890", "encodedOldPass", "User");
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOldPass")).thenReturn(true);

        ChangePasswordRequest request = new ChangePasswordRequest("oldPass", "newPass1", "newPass2");
        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(email, request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testChangePasswordUserNotFound() {
        String email = "missing@example.com";
        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.empty());

        ChangePasswordRequest request = new ChangePasswordRequest("oldPass", "newPass", "newPass");
        assertThrows(ResourceNotFoundException.class, () -> userService.changePassword(email, request));
    }
}
