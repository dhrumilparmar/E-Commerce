package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.CategoryRequest;
import com.ecommerce.userservice.dto.CategoryResponse;
import com.ecommerce.userservice.exception.DuplicateResourceException;
import com.ecommerce.userservice.exception.ResourceNotFoundException;
import com.ecommerce.userservice.model.Category;
import com.ecommerce.userservice.repository.CategoryRepository;
import com.ecommerce.userservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    private CategoryRepository categoryRepository;
    private ProductRepository productRepository;
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        productRepository = mock(ProductRepository.class);
        categoryService = new CategoryService(categoryRepository, productRepository);
    }

    @Test
    void testCreateCategorySuccess() {
        CategoryRequest request = new CategoryRequest("Electronics", "Electronic gadgets");
        when(categoryRepository.existsByName("Electronics")).thenReturn(false);

        Category savedCategory = new Category("Electronics", "Electronic gadgets");
        savedCategory.setId(UUID.randomUUID());
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        CategoryResponse response = categoryService.createCategory(request);

        assertNotNull(response);
        assertEquals("Electronics", response.getName());
        assertEquals("Electronic gadgets", response.getDescription());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void testCreateCategoryDuplicateNameThrowsException() {
        CategoryRequest request = new CategoryRequest("Electronics", "Electronic gadgets");
        when(categoryRepository.existsByName("Electronics")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.createCategory(request));
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void testGetCategoryByIdSuccess() {
        UUID id = UUID.randomUUID();
        Category category = new Category("Books", "Books and literature");
        category.setId(id);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));

        CategoryResponse response = categoryService.getCategoryById(id);

        assertNotNull(response);
        assertEquals("Books", response.getName());
    }

    @Test
    void testGetCategoryByIdNotFound() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(id));
    }

    @Test
    void testGetAllCategories() {
        Category cat1 = new Category("Electronics", "Gadgets");
        cat1.setId(UUID.randomUUID());
        Category cat2 = new Category("Books", "Literature");
        cat2.setId(UUID.randomUUID());

        when(categoryRepository.findAll()).thenReturn(List.of(cat1, cat2));

        List<CategoryResponse> responses = categoryService.getAllCategories();

        assertEquals(2, responses.size());
        assertEquals("Electronics", responses.get(0).getName());
        assertEquals("Books", responses.get(1).getName());
    }

    @Test
    void testUpdateCategorySuccess() {
        UUID id = UUID.randomUUID();
        Category category = new Category("Electronics", "Old desc");
        category.setId(id);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByName("Tech")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryRequest request = new CategoryRequest("Tech", "New desc");
        CategoryResponse response = categoryService.updateCategory(id, request);

        assertEquals("Tech", response.getName());
        assertEquals("New desc", response.getDescription());
    }

    @Test
    void testDeleteCategorySuccess() {
        UUID id = UUID.randomUUID();
        Category category = new Category("Electronics", "Desc");
        category.setId(id);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(productRepository.existsByCategory(category)).thenReturn(false);

        assertDoesNotThrow(() -> categoryService.deleteCategory(id));
        verify(categoryRepository, times(1)).delete(category);
    }

    @Test
    void testDeleteCategoryWithAttachedProductsThrowsException() {
        UUID id = UUID.randomUUID();
        Category category = new Category("Electronics", "Desc");
        category.setId(id);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(productRepository.existsByCategory(category)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> categoryService.deleteCategory(id));
        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
