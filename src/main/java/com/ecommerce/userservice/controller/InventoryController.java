package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.InventoryRequest;
import com.ecommerce.userservice.dto.InventoryResponse;
import com.ecommerce.userservice.dto.StockDeductionRequest;
import com.ecommerce.userservice.dto.StockReversionRequest;
import com.ecommerce.userservice.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{sku}")
    public ResponseEntity<InventoryResponse> getInventoryBySku(@PathVariable String sku) {
        InventoryResponse response = inventoryService.getInventoryBySku(sku);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> initializeOrUpdateStock(@Valid @RequestBody InventoryRequest request) {
        InventoryResponse response = inventoryService.initializeOrUpdateStock(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/deduct")
    public ResponseEntity<Void> deductStock(@Valid @RequestBody StockDeductionRequest request) {
        inventoryService.deductStock(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/revert")
    public ResponseEntity<Void> revertStock(@Valid @RequestBody StockReversionRequest request) {
        inventoryService.revertStock(request);
        return ResponseEntity.ok().build();
    }
}
