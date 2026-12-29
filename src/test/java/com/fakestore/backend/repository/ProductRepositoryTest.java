package com.fakestore.backend.repository;

import com.fakestore.backend.entity.Product;
import com.fakestore.backend.entity.Rating;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        productRepository.save(new Product(
            null,
            "Mens Cotton Jacket",
            new BigDecimal("55.99"),
            "Great outerwear jacket",
            "men's clothing",
            "https://example.com/jacket.jpg",
            new Rating(new BigDecimal("4.7"), 500)
        ));
        productRepository.save(new Product(
            null,
            "Solid Gold Petite Micropave",
            new BigDecimal("168.00"),
            "Satisfaction guaranteed",
            "jewelery",
            "https://example.com/ring.jpg",
            new Rating(new BigDecimal("3.9"), 70)
        ));
    }

    @Test
    void derivedQueriesReturnExpectedResults() {
        assertEquals(1, productRepository.findByTitleContainingIgnoreCase("cotton").size());
        assertEquals(1, productRepository.findByTitleIgnoreCase("mens cotton jacket").size());
        assertEquals(1, productRepository.findByPrice(new BigDecimal("55.99")).size());
        assertEquals(1, productRepository.findByTitleIgnoreCaseAndPrice("mens cotton jacket", new BigDecimal("55.99")).size());
        assertEquals(1, productRepository.findByCategoryIgnoreCase("JEWELERY").size());

        List<Product> inRange = productRepository.findByPriceBetweenOrderByPriceAsc(
            new BigDecimal("50.00"), new BigDecimal("200.00")
        );
        assertEquals(2, inRange.size());
        assertEquals(new BigDecimal("55.99"), inRange.get(0).getPrice());
    }
}
