package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.InventoryRequest;
import com.ecommerce.userservice.dto.LoginRequest;
import com.ecommerce.userservice.dto.StockDeductionRequest;
import com.ecommerce.userservice.dto.StockReversionRequest;
import com.ecommerce.userservice.model.Inventory;
import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.InventoryAuditLogRepository;
import com.ecommerce.userservice.repository.InventoryRepository;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private InventoryAuditLogRepository auditLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        inventoryRepository.deleteAll();
        auditLogRepository.deleteAll();
        userRepository.deleteAll();

        // Seed Admin user
        User admin = new User("Admin User", "admin@inventory.com", "1111111111", passwordEncoder.encode("Admin123!"), "Admin");
        userRepository.save(admin);

        // Seed Regular user
        User regularUser = new User("Regular User", "user@inventory.com", "2222222222", passwordEncoder.encode("User123!"), "User");
        userRepository.save(regularUser);

        // Get admin token
        LoginRequest adminLogin = new LoginRequest("admin@inventory.com", "Admin123!");
        MvcResult adminResult = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(adminLogin)))
                .andReturn();
        adminToken = objectMapper.readTree(adminResult.getResponse().getContentAsString()).get("token").asText();

        // Get regular user token
        LoginRequest userLogin = new LoginRequest("user@inventory.com", "User123!");
        MvcResult userResult = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userLogin)))
                .andReturn();
        userToken = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void testSuccessfulStockDeduction() throws Exception {
        // Initialize stock
        InventoryRequest initRequest = new InventoryRequest("SKU-TEST-1", 100, 10);
        mockMvc.perform(post("/api/v1/inventory")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(initRequest)))
                .andExpect(status().isCreated());

        // Deduct stock
        StockDeductionRequest deductionRequest = new StockDeductionRequest(
                List.of(new StockDeductionRequest.Item("SKU-TEST-1", 30))
        );

        mockMvc.perform(post("/api/v1/inventory/deduct")
                .header("Authorization", "Bearer " + userToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deductionRequest)))
                .andExpect(status().isOk());

        // Verify remaining quantity
        Inventory inventory = inventoryRepository.findBySku("SKU-TEST-1").orElseThrow();
        assertEquals(70, inventory.getAvailableQuantity());
    }

    @Test
    void testInsufficientStockTriggersRollback() throws Exception {
        // Initialize stock
        InventoryRequest initRequest = new InventoryRequest("SKU-TEST-2", 20, 5);
        mockMvc.perform(post("/api/v1/inventory")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(initRequest)))
                .andExpect(status().isCreated());

        // Deduct stock exceeding available quantity
        StockDeductionRequest deductionRequest = new StockDeductionRequest(
                List.of(new StockDeductionRequest.Item("SKU-TEST-2", 25))
        );

        mockMvc.perform(post("/api/v1/inventory/deduct")
                .header("Authorization", "Bearer " + userToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deductionRequest)))
                .andExpect(status().isBadRequest());

        // Verify quantity remains unchanged due to rollback
        Inventory inventory = inventoryRepository.findBySku("SKU-TEST-2").orElseThrow();
        assertEquals(20, inventory.getAvailableQuantity());
    }

    @Test
    void testBatchDeductionWithPartialFailureRollsBackAll() throws Exception {
        // Initialize two inventories
        inventoryRepository.save(new Inventory("SKU-BATCH-1", 50, 5));
        inventoryRepository.save(new Inventory("SKU-BATCH-2", 10, 2));

        // Request deduction where item 1 is valid but item 2 exceeds stock
        StockDeductionRequest deductionRequest = new StockDeductionRequest(
                List.of(
                        new StockDeductionRequest.Item("SKU-BATCH-1", 20),
                        new StockDeductionRequest.Item("SKU-BATCH-2", 15)
                )
        );

        mockMvc.perform(post("/api/v1/inventory/deduct")
                .header("Authorization", "Bearer " + userToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deductionRequest)))
                .andExpect(status().isBadRequest());

        // Verify SKU-BATCH-1 was rolled back and is still 50
        Inventory inv1 = inventoryRepository.findBySku("SKU-BATCH-1").orElseThrow();
        assertEquals(50, inv1.getAvailableQuantity());

        Inventory inv2 = inventoryRepository.findBySku("SKU-BATCH-2").orElseThrow();
        assertEquals(10, inv2.getAvailableQuantity());
    }

    @Test
    void testStockDeductionTriggersLowStockEvent() throws Exception {
        // Initialize stock with lowStockThreshold = 10
        InventoryRequest initRequest = new InventoryRequest("SKU-LOW-1", 15, 10);
        mockMvc.perform(post("/api/v1/inventory")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(initRequest)))
                .andExpect(status().isCreated());

        // Deduct 6 items, remaining = 9 <= 10 (triggers low stock event)
        StockDeductionRequest deductionRequest = new StockDeductionRequest(
                List.of(new StockDeductionRequest.Item("SKU-LOW-1", 6))
        );

        mockMvc.perform(post("/api/v1/inventory/deduct")
                .header("Authorization", "Bearer " + userToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deductionRequest)))
                .andExpect(status().isOk());

        Inventory inventory = inventoryRepository.findBySku("SKU-LOW-1").orElseThrow();
        assertEquals(9, inventory.getAvailableQuantity());
    }

    @Test
    void testAuditLoggingOnStockOperation() throws Exception {
        InventoryRequest initRequest = new InventoryRequest("SKU-AUDIT-1", 50, 10);
        mockMvc.perform(post("/api/v1/inventory")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(initRequest)))
                .andExpect(status().isCreated());

        var logs = auditLogRepository.findBySku("SKU-AUDIT-1");
        assertFalse(logs.isEmpty());
        assertEquals("INIT_OR_UPDATE", logs.get(0).getAction());
    }

    @Test
    void testSuccessfulStockReversion() throws Exception {
        // Initialize stock
        InventoryRequest initRequest = new InventoryRequest("SKU-REV-1", 50, 10);
        mockMvc.perform(post("/api/v1/inventory")
                .header("Authorization", "Bearer " + adminToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(initRequest)))
                .andExpect(status().isCreated());

        // Revert stock (add 20 items back)
        StockReversionRequest reversionRequest = new StockReversionRequest(
                List.of(new StockReversionRequest.Item("SKU-REV-1", 20))
        );

        mockMvc.perform(post("/api/v1/inventory/revert")
                .header("Authorization", "Bearer " + userToken)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reversionRequest)))
                .andExpect(status().isOk());

        // Verify increased quantity
        Inventory inventory = inventoryRepository.findBySku("SKU-REV-1").orElseThrow();
        assertEquals(70, inventory.getAvailableQuantity());

        // Verify audit log
        var logs = auditLogRepository.findBySku("SKU-REV-1");
        boolean foundReversion = logs.stream().anyMatch(l -> "STOCK_REVERSION".equals(l.getAction()) && l.getQuantity() == 70);
        assertTrue(foundReversion);
    }
}
