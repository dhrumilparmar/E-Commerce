package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.CategoryRequest;
import com.ecommerce.userservice.dto.LoginRequest;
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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CategoryIntegrationTest {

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

    @BeforeEach
    void setUp() throws Exception {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        // Seed Admin user
        User admin = new User("Admin User", "admin@category.com", "1111111111", passwordEncoder.encode("Admin123!"), "Admin");
        userRepository.save(admin);

        // Seed Regular user
        User regularUser = new User("Regular User", "user@category.com", "2222222222", passwordEncoder.encode("User123!"), "User");
        userRepository.save(regularUser);

        // Get admin token
        LoginRequest adminLogin = new LoginRequest("admin@category.com", "Admin123!");
        MvcResult adminResult = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(adminLogin)))
                .andReturn();
        adminToken = objectMapper.readTree(adminResult.getResponse().getContentAsString()).get("token").asText();

        // Get regular user token
        LoginRequest userLogin = new LoginRequest("user@category.com", "User123!");
        MvcResult userResult = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userLogin)))
                .andReturn();
        userToken = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void testAdminCanCreateAndGetCategory() throws Exception {
        CategoryRequest request = new CategoryRequest("Electronics", "Electronic devices");

        mockMvc.perform(post("/api/v1/categories")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.description").value("Electronic devices"));

        // Public GET categories
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Electronics"));
    }

    @Test
    void testRegularUserCannotCreateCategory() throws Exception {
        CategoryRequest request = new CategoryRequest("Books", "Books collection");

        mockMvc.perform(post("/api/v1/categories")
                .header("Authorization", "Bearer " + userToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testDuplicateCategoryNameReturnsConflict() throws Exception {
        CategoryRequest request = new CategoryRequest("Clothing", "Apparel");

        // First create
        mockMvc.perform(post("/api/v1/categories")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Duplicate create
        mockMvc.perform(post("/api/v1/categories")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void testDeletionProtectionWithAssociatedProducts() throws Exception {
        Category category = new Category("Home", "Home goods");
        Category savedCategory = categoryRepository.save(category);

        Product product = new Product("Lamp", savedCategory);
        productRepository.save(product);

        // Attempt delete
        mockMvc.perform(delete("/api/v1/categories/" + savedCategory.getId())
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf()))
                .andExpect(status().isBadRequest());
    }
}
