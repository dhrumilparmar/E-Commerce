package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.ProductPageResponse;
import com.ecommerce.userservice.dto.ProductRequest;
import com.ecommerce.userservice.dto.ProductResponse;
import com.ecommerce.userservice.exception.DuplicateResourceException;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.model.Category;
import com.ecommerce.userservice.model.Product;
import com.ecommerce.userservice.repository.CategoryRepository;
import com.ecommerce.userservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        productService = new ProductService(productRepository, categoryRepository);
    }

    @Test
    void testCreateProductSuccess() {
        UUID categoryId = UUID.randomUUID();
        Category category = new Category("Electronics", "Gadgets");
        category.setId(categoryId);

        ProductRequest request = new ProductRequest("SKU-001", "Smartphone", "Latest model", new BigDecimal("999.99"), categoryId, "Apple", "Space Gray", "Standard");

        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));

        Product savedProduct = new Product("SKU-001", "Smartphone", "Latest model", new BigDecimal("999.99"), "Apple", "Space Gray", "Standard", category);
        savedProduct.setId(UUID.randomUUID());
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        ProductResponse response = productService.createProduct(request);

        assertNotNull(response);
        assertEquals("SKU-001", response.getSku());
        assertEquals("Smartphone", response.getName());
        assertEquals(new BigDecimal("999.99"), response.getBasePrice());
        assertEquals(categoryId, response.getCategoryId());
        assertEquals("Apple", response.getBrand());
        assertEquals("Space Gray", response.getColor());
        assertEquals("Standard", response.getSize());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testCreateProductDuplicateSkuThrowsException() {
        UUID categoryId = UUID.randomUUID();
        ProductRequest request = new ProductRequest("SKU-001", "Smartphone", "Latest model", new BigDecimal("999.99"), categoryId);

        when(productRepository.existsBySku("SKU-001")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> productService.createProduct(request));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testCreateProductCategoryNotFoundThrowsException() {
        UUID categoryId = UUID.randomUUID();
        ProductRequest request = new ProductRequest("SKU-001", "Smartphone", "Latest model", new BigDecimal("999.99"), categoryId);

        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.createProduct(request));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testGetProductByIdSuccess() {
        UUID id = UUID.randomUUID();
        Category category = new Category("Electronics", "Gadgets");
        category.setId(UUID.randomUUID());

        Product product = new Product("SKU-001", "Smartphone", "Latest model", new BigDecimal("999.99"), category);
        product.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductById(id);

        assertNotNull(response);
        assertEquals("SKU-001", response.getSku());
    }

    @Test
    void testGetProductByIdNotFound() {
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(id));
    }

    @Test
    void testGetAllProducts() {
        Category category = new Category("Electronics", "Gadgets");
        category.setId(UUID.randomUUID());

        Product p1 = new Product("SKU-001", "Phone", "Desc", new BigDecimal("100"), category);
        p1.setId(UUID.randomUUID());
        Product p2 = new Product("SKU-002", "Laptop", "Desc", new BigDecimal("1200"), category);
        p2.setId(UUID.randomUUID());

        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<ProductResponse> responses = productService.getAllProducts();

        assertEquals(2, responses.size());
        assertEquals("SKU-001", responses.get(0).getSku());
        assertEquals("SKU-002", responses.get(1).getSku());
    }

    @Test
    void testGetProductsPaginated() {
        Category category = new Category("Electronics", "Gadgets");
        category.setId(UUID.randomUUID());

        Product p1 = new Product("SKU-001", "Phone", "Desc", new BigDecimal("100"), category);
        p1.setId(UUID.randomUUID());

        Page<Product> page = new PageImpl<>(List.of(p1), PageRequest.of(0, 10), 1);

        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        ProductPageResponse response = productService.getProducts(0, 10);

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals(1, response.getTotalItems());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getCurrentPage());
        assertEquals("SKU-001", response.getContent().get(0).getSku());
    }

    @Test
    void testDeleteProductSuccess() {
        UUID id = UUID.randomUUID();
        Category category = new Category("Electronics", "Gadgets");
        Product product = new Product("SKU-001", "Phone", "Desc", new BigDecimal("100"), category);
        product.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        assertDoesNotThrow(() -> productService.deleteProduct(id));
        verify(productRepository, times(1)).delete(product);
    }
}
