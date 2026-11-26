package com.ecommerce.userservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class InventoryRequest {

    @NotBlank(message = "SKU is required")
    private String sku;

    @NotNull(message = "Available quantity is required")
    @Min(value = 0, message = "Available quantity must be at least 0")
    private Integer availableQuantity;

    @NotNull(message = "Low stock threshold is required")
    @Min(value = 0, message = "Low stock threshold must be at least 0")
    private Integer lowStockThreshold;

    public InventoryRequest() {
    }

    public InventoryRequest(String sku, Integer availableQuantity, Integer lowStockThreshold) {
        this.sku = sku;
        this.availableQuantity = availableQuantity;
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }
}
