package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.CheckoutSessionResponse;
import com.ecommerce.userservice.dto.InventoryResponse;
import com.ecommerce.userservice.exception.InsufficientStockException;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.model.Cart;
import com.ecommerce.userservice.model.CartItem;
import com.ecommerce.userservice.model.Product;
import com.ecommerce.userservice.model.PromoCode;
import com.ecommerce.userservice.repository.CartRepository;
import com.ecommerce.userservice.repository.ProductRepository;
import com.ecommerce.userservice.repository.PromoCodeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final InventoryService inventoryService;
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10"); // 10% tax rate

    public CartService(CartRepository cartRepository, ProductRepository productRepository, PromoCodeRepository promoCodeRepository, InventoryService inventoryService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.promoCodeRepository = promoCodeRepository;
        this.inventoryService = inventoryService;
    }

    public Cart getOrCreateCart(String id) {
        Cart cart = cartRepository.findById(id);
        if (cart == null) {
            cart = new Cart(id);
            recalculateCartTotals(cart);
            cartRepository.save(cart);
        }
        return cart;
    }

    public Cart addItem(String id, String sku, int quantity) {
        Cart cart = getOrCreateCart(id);
        if (cart.isLocked()) {
            throw new IllegalStateException("Cart is locked for checkout");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product SKU not found: " + sku));

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getSku().equals(sku))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + quantity);
        } else {
            cart.getItems().add(new CartItem(sku, quantity));
        }
        recalculateCartTotals(cart);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return cart;
    }

    public Cart updateItemQuantity(String id, String sku, int quantity) {
        Cart cart = getOrCreateCart(id);
        if (cart.isLocked()) {
            throw new IllegalStateException("Cart is locked for checkout");
        }

        if (quantity <= 0) {
            cart.getItems().removeIf(item -> item.getSku().equals(sku));
        } else {
            Product product = productRepository.findBySku(sku)
                    .orElseThrow(() -> new ResourceNotFoundException("Product SKU not found: " + sku));

            Optional<CartItem> existingItem = cart.getItems().stream()
                    .filter(item -> item.getSku().equals(sku))
                    .findFirst();
            if (existingItem.isPresent()) {
                existingItem.get().setQuantity(quantity);
            } else {
                cart.getItems().add(new CartItem(sku, quantity));
            }
        }
        recalculateCartTotals(cart);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return cart;
    }

    public Cart removeItem(String id, String sku) {
        Cart cart = getOrCreateCart(id);
        if (cart.isLocked()) {
            throw new IllegalStateException("Cart is locked for checkout");
        }

        cart.getItems().removeIf(item -> item.getSku().equals(sku));
        recalculateCartTotals(cart);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return cart;
    }

    public Cart applyPromoCode(String id, String code) {
        Cart cart = getOrCreateCart(id);
        if (cart.isLocked()) {
            throw new IllegalStateException("Cart is locked for checkout");
        }

        PromoCode promoCode = promoCodeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Promo code not found: " + code));

        if (!promoCode.isActive()) {
            throw new IllegalArgumentException("Promo code is inactive");
        }

        if (promoCode.getExpirationDate() != null && promoCode.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Promo code has expired");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            Optional<Product> productOpt = productRepository.findBySku(item.getSku());
            if (productOpt.isPresent()) {
                BigDecimal basePrice = productOpt.get().getBasePrice();
                BigDecimal itemTotal = basePrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                subtotal = subtotal.add(itemTotal);
            }
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        cart.setPromoCode(promoCode.getCode());
        recalculateCartTotals(cart);
        if (cart.getPromoCode() == null) {
            throw new IllegalArgumentException("Cart subtotal does not meet minimum requirement for promo code");
        }
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
        return cart;
    }

    public CheckoutSessionResponse initializeCheckout(String id) {
        Cart cart = getOrCreateCart(id);
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot initialize checkout with an empty cart");
        }
        if (cart.isLocked()) {
            throw new IllegalStateException("Cart is already locked for checkout");
        }

        // Lock cart state
        cart.setLocked(true);
        cartRepository.save(cart);

        try {
            // Verify inventory for all items
            for (CartItem item : cart.getItems()) {
                InventoryResponse inventory = inventoryService.getInventoryBySku(item.getSku());
                if (inventory.getAvailableQuantity() < item.getQuantity()) {
                    throw new InsufficientStockException(item.getSku(), "Insufficient stock for SKU: " + item.getSku() + ". Requested: " + item.getQuantity() + ", Available: " + inventory.getAvailableQuantity());
                }
            }

            // Convert cart into secure Checkout Session object
            return new CheckoutSessionResponse(
                    cart.getId(),
                    cart.getItems(),
                    cart.getSubtotal(),
                    cart.getDiscountAmount(),
                    cart.getPromoCode(),
                    cart.getTaxAmount(),
                    cart.getGrossTotal()
            );
        } catch (Exception e) {
            // Unlock cart on failure/rollback
            cart.setLocked(false);
            cartRepository.save(cart);
            throw e;
        }
    }

    public void clearCart(String id) {
        cartRepository.delete(id);
    }

    private void recalculateCartTotals(Cart cart) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            Optional<Product> productOpt = productRepository.findBySku(item.getSku());
            if (productOpt.isPresent()) {
                BigDecimal basePrice = productOpt.get().getBasePrice();
                BigDecimal itemTotal = basePrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                subtotal = subtotal.add(itemTotal);
            }
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discountAmount = BigDecimal.ZERO;
        if (cart.getPromoCode() != null && !cart.getPromoCode().isEmpty()) {
            Optional<PromoCode> promoOpt = promoCodeRepository.findByCode(cart.getPromoCode());
            if (promoOpt.isPresent()) {
                PromoCode promo = promoOpt.get();
                if (promo.isActive() && (promo.getExpirationDate() == null || promo.getExpirationDate().isAfter(LocalDateTime.now()))
                        && subtotal.compareTo(promo.getMinCartValue()) >= 0) {
                    if (promo.getDiscountType() == PromoCode.DiscountType.PERCENTAGE) {
                        discountAmount = subtotal.multiply(promo.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    } else {
                        discountAmount = promo.getDiscountValue();
                    }
                    if (discountAmount.compareTo(subtotal) > 0) {
                        discountAmount = subtotal;
                    }
                } else {
                    cart.setPromoCode(null);
                }
            } else {
                cart.setPromoCode(null);
            }
        }
        discountAmount = discountAmount.setScale(2, RoundingMode.HALF_UP);
        cart.setDiscountAmount(discountAmount);

        BigDecimal discountedSubtotal = subtotal.subtract(discountAmount);
        if (discountedSubtotal.compareTo(BigDecimal.ZERO) < 0) {
            discountedSubtotal = BigDecimal.ZERO;
        }

        BigDecimal taxAmount = discountedSubtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal grossTotal = discountedSubtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        cart.setSubtotal(subtotal);
        cart.setTaxAmount(taxAmount);
        cart.setGrossTotal(grossTotal);
    }
}
