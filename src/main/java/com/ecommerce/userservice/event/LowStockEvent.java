package com.ecommerce.userservice.event;

public class LowStockEvent {
    private final String sku;
    private final Integer remainingQuantity;
    private final Integer lowStockThreshold;

    public LowStockEvent(String sku, Integer remainingQuantity, Integer lowStockThreshold) {
        this.sku = sku;
        this.remainingQuantity = remainingQuantity;
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getSku() {
        return sku;
    }

    public Integer getRemainingQuantity() {
        return remainingQuantity;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }
}
