package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.RegistrationRequest;
import com.ecommerce.userservice.dto.UpdateProfileRequest;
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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerProfileTest {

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
    void testGetProfileSuccess() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Alice Smith", "alice.smith@example.com", "9123456789", "Password123!", "Password123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("alice.smith@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        mockMvc.perform(get("/api/v1/users/profile")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.email").value("alice.smith@example.com"))
                .andExpect(jsonPath("$.phoneNumber").value("9123456789"));
    }

    @Test
    void testGetProfileWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/v1/users/profile"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateProfileSuccess() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Bob Smith", "bob.smith@example.com", "9123456790", "Password123!", "Password123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("bob.smith@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        UpdateProfileRequest updateRequest = new UpdateProfileRequest("Robert Smith");

        mockMvc.perform(put("/api/v1/users/profile")
                .with(csrf())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Robert Smith"))
                .andExpect(jsonPath("$.email").value("bob.smith@example.com"))
                .andExpect(jsonPath("$.phoneNumber").value("9123456790"));
    }

    @Test
    void testUpdateProfileBlankName() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Charlie Smith", "charlie.smith@example.com", "9123456791", "Password123!", "Password123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("charlie.smith@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        UpdateProfileRequest updateRequest = new UpdateProfileRequest("");

        mockMvc.perform(put("/api/v1/users/profile")
                .with(csrf())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void testUpdateProfileEmailAndPhoneReadOnly() throws Exception {
        RegistrationRequest regRequest = new RegistrationRequest(
                "Dave Smith", "dave.smith@example.com", "9123456792", "Password123!", "Password123!"
        );
        mockMvc.perform(post("/api/v1/users/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regRequest)));

        User user = userRepository.findByEmail("dave.smith@example.com").orElseThrow();
        String token = jwtService.generateToken(user);

        String jsonPayload = "{ \"name\": \"David Smith\", \"email\": \"hacked@example.com\", \"phoneNumber\": \"0000000000\" }";

        mockMvc.perform(put("/api/v1/users/profile")
                .with(csrf())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("David Smith"))
                .andExpect(jsonPath("$.email").value("dave.smith@example.com"))
                .andExpect(jsonPath("$.phoneNumber").value("9123456792"));
    }

    @Test
    void testUpdateProfileWithoutJwt() throws Exception {
        UpdateProfileRequest updateRequest = new UpdateProfileRequest("New Name");
        mockMvc.perform(put("/api/v1/users/profile")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden());
    }
}
