package com.ecommerce.userservice.repository;

import com.ecommerce.userservice.model.Category;
import com.ecommerce.userservice.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    boolean existsByCategory(Category category);
    long countByCategory(Category category);
    boolean existsBySku(String sku);
    java.util.Optional<Product> findBySku(String sku);
}
