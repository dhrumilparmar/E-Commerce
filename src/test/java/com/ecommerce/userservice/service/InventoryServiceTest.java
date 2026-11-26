package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.InventoryRequest;
import com.ecommerce.userservice.dto.InventoryResponse;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.model.Inventory;
import com.ecommerce.userservice.repository.InventoryAuditLogRepository;
import com.ecommerce.userservice.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InventoryServiceTest {

    private InventoryRepository inventoryRepository;
    private InventoryAuditLogRepository auditLogRepository;
    private ApplicationEventPublisher eventPublisher;
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryRepository = mock(InventoryRepository.class);
        auditLogRepository = mock(InventoryAuditLogRepository.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        inventoryService = new InventoryService(inventoryRepository, auditLogRepository, eventPublisher);
    }

    @Test
    void testGetInventoryBySkuSuccess() {
        Inventory inventory = new Inventory("SKU-123", 50, 5);
        inventory.setId(UUID.randomUUID());

        when(inventoryRepository.findBySku("SKU-123")).thenReturn(Optional.of(inventory));

        InventoryResponse response = inventoryService.getInventoryBySku("SKU-123");

        assertNotNull(response);
        assertEquals("SKU-123", response.getSku());
        assertEquals(50, response.getAvailableQuantity());
        assertEquals(5, response.getLowStockThreshold());
    }

    @Test
    void testGetInventoryBySkuNotFound() {
        when(inventoryRepository.findBySku("SKU-999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            inventoryService.getInventoryBySku("SKU-999");
        });
    }

    @Test
    void testInitializeOrUpdateStockSuccess() {
        InventoryRequest request = new InventoryRequest("SKU-123", 100, 10);

        when(inventoryRepository.findBySku("SKU-123")).thenReturn(Optional.empty());

        Inventory savedInventory = new Inventory("SKU-123", 100, 10);
        savedInventory.setId(UUID.randomUUID());

        when(inventoryRepository.save(any(Inventory.class))).thenReturn(savedInventory);

        InventoryResponse response = inventoryService.initializeOrUpdateStock(request);

        assertNotNull(response);
        assertEquals("SKU-123", response.getSku());
        assertEquals(100, response.getAvailableQuantity());
        assertEquals(10, response.getLowStockThreshold());
    }
}
