package com.fakestore.backend.repository;

import com.fakestore.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Data access layer for {@link Product} entities.
 * Uses Spring Data JPA derived query methods so Hibernate generates
 * parameterized SQL automatically (preventing SQL injection).
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByTitleContainingIgnoreCase(String title);

    List<Product> findByTitleIgnoreCase(String title);

    List<Product> findByPrice(BigDecimal price);

    List<Product> findByTitleIgnoreCaseAndPrice(String title, BigDecimal price);

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByPriceBetweenOrderByPriceAsc(BigDecimal minPrice, BigDecimal maxPrice);
}
