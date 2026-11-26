package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.InventoryRequest;
import com.ecommerce.userservice.dto.InventoryResponse;
import com.ecommerce.userservice.dto.StockDeductionRequest;
import com.ecommerce.userservice.dto.StockReversionRequest;
import com.ecommerce.userservice.event.LowStockEvent;
import com.ecommerce.userservice.exception.InsufficientStockException;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.model.Inventory;
import com.ecommerce.userservice.model.InventoryAuditLog;
import com.ecommerce.userservice.repository.InventoryAuditLogRepository;
import com.ecommerce.userservice.repository.InventoryRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryAuditLogRepository auditLogRepository;
    private final ApplicationEventPublisher eventPublisher;

    public InventoryService(InventoryRepository inventoryRepository,
                            InventoryAuditLogRepository auditLogRepository,
                            ApplicationEventPublisher eventPublisher) {
        this.inventoryRepository = inventoryRepository;
        this.auditLogRepository = auditLogRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventoryBySku(String sku) {
        Inventory inventory = inventoryRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for SKU: " + sku));
        return mapToResponse(inventory);
    }

    @Transactional
    public InventoryResponse initializeOrUpdateStock(InventoryRequest request) {
        Inventory inventory = inventoryRepository.findBySku(request.getSku())
                .orElse(new Inventory(request.getSku(), request.getAvailableQuantity(), request.getLowStockThreshold()));

        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setLowStockThreshold(request.getLowStockThreshold());

        Inventory saved = inventoryRepository.save(inventory);

        auditLogRepository.save(new InventoryAuditLog(saved.getSku(), saved.getAvailableQuantity(), saved.getLowStockThreshold(), "INIT_OR_UPDATE"));

        return mapToResponse(saved);
    }

    @Transactional
    public void deductStock(StockDeductionRequest request) {
        for (StockDeductionRequest.Item item : request.getItems()) {
            Inventory inventory = inventoryRepository.findBySku(item.getSku())
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for SKU: " + item.getSku()));

            if (inventory.getAvailableQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(item.getSku(), "Insufficient stock for SKU: " + item.getSku() + ". Requested: " + item.getQuantity() + ", Available: " + inventory.getAvailableQuantity());
            }

            int newQuantity = inventory.getAvailableQuantity() - item.getQuantity();
            inventory.setAvailableQuantity(newQuantity);
            inventoryRepository.save(inventory);

            auditLogRepository.save(new InventoryAuditLog(inventory.getSku(), newQuantity, inventory.getLowStockThreshold(), "STOCK_DEDUCTION"));

            if (newQuantity <= inventory.getLowStockThreshold()) {
                eventPublisher.publishEvent(new LowStockEvent(inventory.getSku(), newQuantity, inventory.getLowStockThreshold()));
            }
        }
    }

    @Transactional
    public void revertStock(StockReversionRequest request) {
        for (StockReversionRequest.Item item : request.getItems()) {
            Inventory inventory = inventoryRepository.findBySku(item.getSku())
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for SKU: " + item.getSku()));

            int newQuantity = inventory.getAvailableQuantity() + item.getQuantity();
            inventory.setAvailableQuantity(newQuantity);
            inventoryRepository.save(inventory);

            auditLogRepository.save(new InventoryAuditLog(inventory.getSku(), newQuantity, inventory.getLowStockThreshold(), "STOCK_REVERSION"));
        }
    }

    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void auditInventoryLevels() {
        List<Inventory> inventories = inventoryRepository.findAll();
        for (Inventory inv : inventories) {
            auditLogRepository.save(new InventoryAuditLog(
                    inv.getSku(),
                    inv.getAvailableQuantity(),
                    inv.getLowStockThreshold(),
                    "SCHEDULED_AUDIT"
            ));
        }
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getSku(),
                inventory.getAvailableQuantity(),
                inventory.getLowStockThreshold(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }
}
