package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.ChangePasswordRequest;
import com.ecommerce.userservice.dto.LoginRequest;
import com.ecommerce.userservice.dto.RegistrationRequest;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.UserRepository;
import com.ecommerce.userservice.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerPasswordTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void testPasswordChangeSuccessAndLoginVerification() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Password User", "pass.user@example.com", "9876543210", "OldPass123!", "OldPass123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("pass.user@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        // 1. Change password
        ChangePasswordRequest changeRequest = new ChangePasswordRequest("OldPass123!", "NewPass123!", "NewPass123!");
        mockMvc.perform(put("/api/v1/users/profile/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(changeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));

        // 2. Old password login fails
        LoginRequest oldLogin = new LoginRequest("pass.user@example.com", "OldPass123!");
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(oldLogin)))
                .andExpect(status().isUnauthorized());

        // 3. New password login succeeds
        LoginRequest newLogin = new LoginRequest("pass.user@example.com", "NewPass123!");
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());

        // 4. Original JWT remains valid for subsequent requests
        mockMvc.perform(get("/api/v1/users/profile")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("pass.user@example.com"));
    }

    @Test
    void testPasswordChangeIncorrectCurrentPassword() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Wrong Pass User", "wrong.pass@example.com", "9876543211", "OldPass123!", "OldPass123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("wrong.pass@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        ChangePasswordRequest changeRequest = new ChangePasswordRequest("IncorrectPass!", "NewPass123!", "NewPass123!");
        mockMvc.perform(put("/api/v1/users/profile/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(changeRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));
    }

    @Test
    void testPasswordChangeMismatchedNewPasswords() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Mismatch User", "mismatch@example.com", "9876543212", "OldPass123!", "OldPass123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("mismatch@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        ChangePasswordRequest changeRequest = new ChangePasswordRequest("OldPass123!", "NewPass123!", "DifferentPass123!");
        mockMvc.perform(put("/api/v1/users/profile/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(changeRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("New password and confirm password do not match"));
    }

    @Test
    void testPasswordChangeBlankFields() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Blank User", "blank@example.com", "9876543213", "OldPass123!", "OldPass123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("blank@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        ChangePasswordRequest changeRequest = new ChangePasswordRequest("", "NewPass123!", "NewPass123!");
        mockMvc.perform(put("/api/v1/users/profile/password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(changeRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void testPasswordChangeWithoutJwt() throws Exception {
        ChangePasswordRequest changeRequest = new ChangePasswordRequest("OldPass123!", "NewPass123!", "NewPass123!");
        mockMvc.perform(put("/api/v1/users/profile/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(changeRequest)))
                .andExpect(status().isForbidden());
    }
}
