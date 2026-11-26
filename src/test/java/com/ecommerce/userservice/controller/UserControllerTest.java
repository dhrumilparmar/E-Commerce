package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.config.SecurityConfig;
import com.ecommerce.userservice.dto.RegistrationRequest;
import com.ecommerce.userservice.dto.RegistrationResponse;
import com.ecommerce.userservice.exception.DuplicateResourceException;
import com.ecommerce.userservice.security.JwtAuthenticationFilter;
import com.ecommerce.userservice.security.JwtService;
import com.ecommerce.userservice.service.AuthService;
import com.ecommerce.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void configurePassThroughFilter() throws ServletException, IOException {
        // Make the mock filter pass through so it doesn't block the request chain
        doAnswer(invocation -> {
            HttpServletRequest request = invocation.getArgument(0);
            HttpServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void testRegisterSuccess() throws Exception {
        RegistrationRequest request = new RegistrationRequest(
                "Alice", "alice@example.com", "9876543210", "securePass123", "securePass123"
        );

        RegistrationResponse response = new RegistrationResponse(
                UUID.randomUUID(), "Alice", "alice@example.com", "9876543210", "User"
        );

        when(userService.register(any(RegistrationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.role").value("User"));
    }

    @Test
    void testRegisterValidationFailure() throws Exception {
        RegistrationRequest request = new RegistrationRequest(
                "", "invalid-email", "", "", ""
        );

        mockMvc.perform(post("/api/v1/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void testRegisterDuplicateEmail() throws Exception {
        RegistrationRequest request = new RegistrationRequest(
                "Alice", "alice@example.com", "9876543210", "securePass123", "securePass123"
        );

        when(userService.register(any(RegistrationRequest.class)))
                .thenThrow(new DuplicateResourceException("email", "Email is already in use"));

        mockMvc.perform(post("/api/v1/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email is already in use"));
    }
}

