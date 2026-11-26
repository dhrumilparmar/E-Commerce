package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.dto.CheckoutSessionResponse;
import com.ecommerce.userservice.model.Cart;
import com.ecommerce.userservice.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cart> getCart(@PathVariable String id) {
        Cart cart = cartService.getOrCreateCart(id);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<Cart> addItem(@PathVariable String id, @RequestBody Map<String, Object> payload) {
        String sku = (String) payload.get("sku");
        Integer quantity = payload.get("quantity") != null ? ((Number) payload.get("quantity")).intValue() : 1;
        Cart cart = cartService.addItem(id, sku, quantity);
        return ResponseEntity.ok(cart);
    }

    @PutMapping("/{id}/items")
    public ResponseEntity<Cart> updateItemQuantity(@PathVariable String id, @RequestBody Map<String, Object> payload) {
        String sku = (String) payload.get("sku");
        Integer quantity = payload.get("quantity") != null ? ((Number) payload.get("quantity")).intValue() : 0;
        Cart cart = cartService.updateItemQuantity(id, sku, quantity);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/{id}/items/{sku}")
    public ResponseEntity<Cart> removeItem(@PathVariable String id, @PathVariable String sku) {
        Cart cart = cartService.removeItem(id, sku);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/{id}/promo")
    public ResponseEntity<Cart> applyPromoCode(@PathVariable String id, @RequestBody Map<String, Object> payload) {
        String code = (String) payload.get("code");
        Cart cart = cartService.applyPromoCode(id, code);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/{id}/checkout/init")
    public ResponseEntity<CheckoutSessionResponse> initializeCheckout(@PathVariable String id) {
        CheckoutSessionResponse session = cartService.initializeCheckout(id);
        return ResponseEntity.ok(session);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> clearCart(@PathVariable String id) {
        cartService.clearCart(id);
        return ResponseEntity.noContent().build();
    }
}
