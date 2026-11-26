package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.LoginRequest;
import com.ecommerce.userservice.dto.ProductRequest;
import com.ecommerce.userservice.model.Category;
import com.ecommerce.userservice.model.Product;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.CategoryRepository;
import com.ecommerce.userservice.repository.ProductRepository;
import com.ecommerce.userservice.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String userToken;
    private Category savedCategory;

    @BeforeEach
    void setUp() throws Exception {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        // Seed Admin user
        User admin = new User("Admin User", "admin@product.com", "1111111111", passwordEncoder.encode("Admin123!"), "Admin");
        userRepository.save(admin);

        // Seed Regular user
        User regularUser = new User("Regular User", "user@product.com", "2222222222", passwordEncoder.encode("User123!"), "User");
        userRepository.save(regularUser);

        // Seed Category
        Category category = new Category("Electronics", "Electronic devices");
        savedCategory = categoryRepository.save(category);

        // Get admin token
        LoginRequest adminLogin = new LoginRequest("admin@product.com", "Admin123!");
        MvcResult adminResult = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(adminLogin)))
                .andReturn();
        adminToken = objectMapper.readTree(adminResult.getResponse().getContentAsString()).get("token").asText();

        // Get regular user token
        LoginRequest userLogin = new LoginRequest("user@product.com", "User123!");
        MvcResult userResult = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userLogin)))
                .andReturn();
        userToken = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void testAdminCreatesProductSuccess() throws Exception {
        ProductRequest request = new ProductRequest("SKU-PROD-1", "Smartphone", "OLED screen", new BigDecimal("799.99"), savedCategory.getId(), "Samsung", "Black", "XL");

        mockMvc.perform(post("/api/v1/products")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("SKU-PROD-1"))
                .andExpect(jsonPath("$.name").value("Smartphone"))
                .andExpect(jsonPath("$.categoryName").value("Electronics"))
                .andExpect(jsonPath("$.brand").value("Samsung"))
                .andExpect(jsonPath("$.color").value("Black"))
                .andExpect(jsonPath("$.size").value("XL"));
    }

    @Test
    void testRegularUserCannotCreateProduct() throws Exception {
        ProductRequest request = new ProductRequest("SKU-PROD-2", "Laptop", "Work laptop", new BigDecimal("1299.99"), savedCategory.getId(), "Apple", "Silver", "15-inch");

        mockMvc.perform(post("/api/v1/products")
                .header("Authorization", "Bearer " + userToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetProductsList() throws Exception {
        Product product = new Product("SKU-PROD-3", "Tablet", "Compact tablet", new BigDecimal("399.99"), savedCategory);
        productRepository.save(product);

        mockMvc.perform(get("/api/v1/products?page=0&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].sku").value("SKU-PROD-3"))
                .andExpect(jsonPath("$.content[0].name").value("Tablet"))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.currentPage").value(0));
    }
}
