package com.ecommerce.userservice.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @RestController
    static class TestController {
        @GetMapping("/test/invalid-credentials")
        public String trigger() {
            throw new InvalidCredentialsException();
        }

        @GetMapping("/test/resource-not-found")
        public String triggerNotFound() {
            throw new ResourceNotFoundException("User not found");
        }

        @GetMapping("/test/insufficient-stock")
        public String triggerInsufficientStock() {
            throw new InsufficientStockException("SKU-123", "Insufficient stock");
        }
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void invalidCredentialsException_returns401WithExpectedBody() throws Exception {
        mockMvc.perform(get("/test/invalid-credentials"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid email or password"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void resourceNotFoundException_returns404WithExpectedBody() throws Exception {
        mockMvc.perform(get("/test/resource-not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void insufficientStockException_returns400WithExpectedBody() throws Exception {
        mockMvc.perform(get("/test/insufficient-stock"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Insufficient stock"))
                .andExpect(jsonPath("$.errors").isArray());
    }
}
