package com.ecommerce.userservice.exception;

public class InsufficientStockException extends RuntimeException {
    private final String sku;

    public InsufficientStockException(String sku, String message) {
        super(message);
        this.sku = sku;
    }

    public InsufficientStockException(String message) {
        super(message);
        this.sku = null;
    }

    public String getSku() {
        return sku;
    }
}
