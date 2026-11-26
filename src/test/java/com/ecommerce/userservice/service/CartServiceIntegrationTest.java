package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.CheckoutSessionResponse;
import com.ecommerce.userservice.dto.InventoryResponse;
import com.ecommerce.userservice.exception.InsufficientStockException;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.model.Cart;
import com.ecommerce.userservice.model.Category;
import com.ecommerce.userservice.model.Product;
import com.ecommerce.userservice.model.PromoCode;
import com.ecommerce.userservice.repository.CategoryRepository;
import com.ecommerce.userservice.repository.ProductRepository;
import com.ecommerce.userservice.repository.PromoCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@Transactional
class CartServiceIntegrationTest {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PromoCodeRepository promoCodeRepository;

    @MockBean
    private InventoryService inventoryService;

    @MockBean
    private RedisTemplate<String, Object> redisTemplate;

    @MockBean
    private ValueOperations<String, Object> valueOperations;

    private final Map<String, Cart> redisStore = new HashMap<>();

    private Category testCategory;
    private Product testProduct;
    private PromoCode percentagePromo;
    private PromoCode flatPromo;
    private PromoCode expiredPromo;
    private PromoCode minValPromo;

    @BeforeEach
    void setUp() {
        redisStore.clear();
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return redisStore.get(key);
        });
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Cart cart = invocation.getArgument(1);
            redisStore.put(key, cart);
            return null;
        }).when(valueOperations).set(anyString(), any(), any());

        testCategory = new Category("Electronics", "Electronic items");
        categoryRepository.save(testCategory);

        testProduct = new Product("TEST-SKU-001", "Test Product", "Description", BigDecimal.valueOf(100.00), "Brand", "Black", "M", testCategory);
        productRepository.save(testProduct);

        percentagePromo = new PromoCode("SAVE10", PromoCode.DiscountType.PERCENTAGE, BigDecimal.valueOf(10), BigDecimal.valueOf(0), LocalDateTime.now().plusDays(5), true);
        promoCodeRepository.save(percentagePromo);

        flatPromo = new PromoCode("FLAT20", PromoCode.DiscountType.FLAT, BigDecimal.valueOf(20), BigDecimal.valueOf(0), LocalDateTime.now().plusDays(5), true);
        promoCodeRepository.save(flatPromo);

        expiredPromo = new PromoCode("EXPIRED", PromoCode.DiscountType.PERCENTAGE, BigDecimal.valueOf(10), BigDecimal.valueOf(0), LocalDateTime.now().minusDays(1), true);
        promoCodeRepository.save(expiredPromo);

        minValPromo = new PromoCode("HIGHMIN", PromoCode.DiscountType.FLAT, BigDecimal.valueOf(10), BigDecimal.valueOf(500), LocalDateTime.now().plusDays(5), true);
        promoCodeRepository.save(minValPromo);
    }

    @Test
    void testAddItemSuccessfullyWithCatalogVerification() {
        Cart cart = cartService.addItem("user-100", "TEST-SKU-001", 2);

        assertNotNull(cart);
        assertEquals(1, cart.getItems().size());
        assertEquals("TEST-SKU-001", cart.getItems().get(0).getSku());
        assertEquals(2, cart.getItems().get(0).getQuantity());
        assertEquals(0, BigDecimal.valueOf(200.00).compareTo(cart.getSubtotal()));
        assertEquals(0, BigDecimal.valueOf(20.00).compareTo(cart.getTaxAmount()));
        assertEquals(0, BigDecimal.valueOf(220.00).compareTo(cart.getGrossTotal()));
        verify(valueOperations, atLeastOnce()).set(eq("cart:user-100"), any(Cart.class), any());
    }

    @Test
    void testAddItemWithInvalidSkuThrowsResourceNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> {
            cartService.addItem("user-100", "INVALID-SKU", 1);
        });
    }

    @Test
    void testAddItemWithZeroOrNegativeQuantityThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            cartService.addItem("user-100", "TEST-SKU-001", 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            cartService.addItem("user-100", "TEST-SKU-001", -1);
        });
    }

    @Test
    void testUpdateItemQuantityAndRecalculateTotals() {
        cartService.addItem("user-100", "TEST-SKU-001", 2);
        Cart updatedCart = cartService.updateItemQuantity("user-100", "TEST-SKU-001", 5);

        assertEquals(1, updatedCart.getItems().size());
        assertEquals(5, updatedCart.getItems().get(0).getQuantity());
        assertEquals(0, BigDecimal.valueOf(500.00).compareTo(updatedCart.getSubtotal()));
        assertEquals(0, BigDecimal.valueOf(50.00).compareTo(updatedCart.getTaxAmount()));
        assertEquals(0, BigDecimal.valueOf(550.00).compareTo(updatedCart.getGrossTotal()));
    }

    @Test
    void testRemoveItemFromCartAndRecalculateTotals() {
        cartService.addItem("user-100", "TEST-SKU-001", 2);
        Cart updatedCart = cartService.removeItem("user-100", "TEST-SKU-001");

        assertTrue(updatedCart.getItems().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(updatedCart.getSubtotal()));
        assertEquals(0, BigDecimal.ZERO.compareTo(updatedCart.getTaxAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(updatedCart.getGrossTotal()));
    }

    @Test
    void testApplyPercentagePromoCodeSuccessfully() {
        cartService.addItem("user-100", "TEST-SKU-001", 2); // Subtotal 200.00
        Cart cart = cartService.applyPromoCode("user-100", "SAVE10");

        assertEquals("SAVE10", cart.getPromoCode());
        assertEquals(0, BigDecimal.valueOf(20.00).compareTo(cart.getDiscountAmount()), "Expected discount amount to be 20.00"); // 10% of 200
        assertEquals(0, BigDecimal.valueOf(180.00).compareTo(cart.getSubtotal().subtract(cart.getDiscountAmount())));
        assertEquals(0, BigDecimal.valueOf(18.00).compareTo(cart.getTaxAmount())); // 10% of (200 - 20)
        assertEquals(0, BigDecimal.valueOf(198.00).compareTo(cart.getGrossTotal())); // 180 + 18
    }

    @Test
    void testApplyFlatPromoCodeSuccessfully() {
        cartService.addItem("user-100", "TEST-SKU-001", 2); // Subtotal 200.00
        Cart cart = cartService.applyPromoCode("user-100", "FLAT20");

        assertEquals("FLAT20", cart.getPromoCode());
        assertEquals(0, BigDecimal.valueOf(20.00).compareTo(cart.getDiscountAmount()));
        assertEquals(0, BigDecimal.valueOf(18.00).compareTo(cart.getTaxAmount())); // 10% of (200 - 20)
        assertEquals(0, BigDecimal.valueOf(198.00).compareTo(cart.getGrossTotal()));
    }

    @Test
    void testApplyNonExistentPromoCodeThrowsResourceNotFound() {
        cartService.addItem("user-100", "TEST-SKU-001", 2);
        assertThrows(ResourceNotFoundException.class, () -> {
            cartService.applyPromoCode("user-100", "INVALID");
        });
    }

    @Test
    void testApplyExpiredPromoCodeThrowsException() {
        cartService.addItem("user-100", "TEST-SKU-001", 2);
        assertThrows(IllegalArgumentException.class, () -> {
            cartService.applyPromoCode("user-100", "EXPIRED");
        });
    }

    @Test
    void testApplyMinCartValueNotMetThrowsException() {
        cartService.addItem("user-100", "TEST-SKU-001", 1); // Subtotal 100.00, min is 500
        assertThrows(IllegalArgumentException.class, () -> {
            cartService.applyPromoCode("user-100", "HIGHMIN");
        });
    }

    @Test
    void testInitializeCheckoutSuccess() {
        cartService.addItem("user-100", "TEST-SKU-001", 2);
        when(inventoryService.getInventoryBySku("TEST-SKU-001"))
                .thenReturn(new InventoryResponse(UUID.randomUUID(), "TEST-SKU-001", 10, 2, LocalDateTime.now(), LocalDateTime.now()));

        CheckoutSessionResponse response = cartService.initializeCheckout("user-100");

        assertNotNull(response);
        assertNotNull(response.getSessionId());
        assertEquals("user-100", response.getCartId());
        assertEquals(1, response.getItems().size());
        assertEquals("INITIALIZED", response.getStatus());
    }

    @Test
    void testInitializeCheckoutInsufficientStockRollbackLock() {
        cartService.addItem("user-100", "TEST-SKU-001", 5);
        when(inventoryService.getInventoryBySku("TEST-SKU-001"))
                .thenReturn(new InventoryResponse(UUID.randomUUID(), "TEST-SKU-001", 2, 2, LocalDateTime.now(), LocalDateTime.now()));

        assertThrows(InsufficientStockException.class, () -> {
            cartService.initializeCheckout("user-100");
        });

        // Verify cart is unlocked after rollback
        Cart cart = cartService.getOrCreateCart("user-100");
        assertFalse(cart.isLocked());
    }

    @Test
    void testCartLockedRejectsModifications() {
        cartService.addItem("user-100", "TEST-SKU-001", 2);
        when(inventoryService.getInventoryBySku("TEST-SKU-001"))
                .thenReturn(new InventoryResponse(UUID.randomUUID(), "TEST-SKU-001", 10, 2, LocalDateTime.now(), LocalDateTime.now()));

        // Initialize checkout to lock cart
        cartService.initializeCheckout("user-100");
        Cart lockedCart = cartService.getOrCreateCart("user-100");
        assertTrue(lockedCart.isLocked());

        // Attempting to modify locked cart should throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> {
            cartService.addItem("user-100", "TEST-SKU-001", 1);
        });

        assertThrows(IllegalStateException.class, () -> {
            cartService.updateItemQuantity("user-100", "TEST-SKU-001", 1);
        });

        assertThrows(IllegalStateException.class, () -> {
            cartService.removeItem("user-100", "TEST-SKU-001");
        });

        assertThrows(IllegalStateException.class, () -> {
            cartService.applyPromoCode("user-100", "SAVE10");
        });
    }
}
