package com.ecommerce.userservice.specification;

import com.ecommerce.userservice.model.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ProductSpecification {

    public static Specification<Product> filterBy(String brand, String color, String size, BigDecimal minPrice, BigDecimal maxPrice) {
        return Specification.where(hasBrand(brand))
                .and(hasColor(color))
                .and(hasSize(size))
                .and(priceGreaterThanOrEqual(minPrice))
                .and(priceLessThanOrEqual(maxPrice));
    }

    public static Specification<Product> hasBrand(String brand) {
        return (root, query, criteriaBuilder) -> {
            if (brand == null || brand.trim().isEmpty()) {
                return null;
            }
            List<String> brands = Arrays.stream(brand.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            if (brands.isEmpty()) {
                return null;
            }
            return root.get("brand").in(brands);
        };
    }

    public static Specification<Product> hasColor(String color) {
        return (root, query, criteriaBuilder) -> {
            if (color == null || color.trim().isEmpty()) {
                return null;
            }
            List<String> colors = Arrays.stream(color.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            if (colors.isEmpty()) {
                return null;
            }
            return root.get("color").in(colors);
        };
    }

    public static Specification<Product> hasSize(String size) {
        return (root, query, criteriaBuilder) -> {
            if (size == null || size.trim().isEmpty()) {
                return null;
            }
            List<String> sizes = Arrays.stream(size.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            if (sizes.isEmpty()) {
                return null;
            }
            return root.get("size").in(sizes);
        };
    }

    public static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minPrice == null) {
                return null;
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("basePrice"), minPrice);
        };
    }

    public static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> {
            if (maxPrice == null) {
                return null;
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("basePrice"), maxPrice);
        };
    }
}
