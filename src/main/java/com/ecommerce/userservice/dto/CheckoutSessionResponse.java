package com.ecommerce.userservice.dto;

import com.ecommerce.userservice.model.CartItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class CheckoutSessionResponse {
    private String sessionId;
    private String cartId;
    private List<CartItem> items;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private String promoCode;
    private BigDecimal taxAmount;
    private BigDecimal grossTotal;
    private String status;
    private LocalDateTime createdAt;

    public CheckoutSessionResponse(String cartId, List<CartItem> items, BigDecimal subtotal, BigDecimal discountAmount, String promoCode, BigDecimal taxAmount, BigDecimal grossTotal) {
        this.sessionId = "CHKSESS-" + UUID.randomUUID().toString();
        this.cartId = cartId;
        this.items = items;
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.promoCode = promoCode;
        this.taxAmount = taxAmount;
        this.grossTotal = grossTotal;
        this.status = "INITIALIZED";
        this.createdAt = LocalDateTime.now();
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getCartId() {
        return cartId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getGrossTotal() {
        return grossTotal;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
