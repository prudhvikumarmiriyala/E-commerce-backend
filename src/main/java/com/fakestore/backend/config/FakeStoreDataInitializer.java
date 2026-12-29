package com.fakestore.backend.config;

import com.fakestore.backend.dto.ExternalProductDto;
import com.fakestore.backend.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

/**
 * Idempotently imports all 20 original products from https://fakestoreapi.com/products
 * on application startup while preserving their original IDs (1-20).
 *
 * Uses parameterized JDBC inserts for missing IDs so Hibernate's IDENTITY generator
 * remains cleanly reserved for newly created products via POST /api/products.
 */
@Component
@ConditionalOnProperty(name = "fakestore.seed.enabled", havingValue = "true", matchIfMissing = true)
public class FakeStoreDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FakeStoreDataInitializer.class);

    private static final String INSERT_SQL = """
        INSERT INTO products (id, title, price, description, category, image_url, rating_rate, rating_count)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

    private final RestClient fakeStoreRestClient;
    private final ProductRepository productRepository;
    private final JdbcTemplate jdbcTemplate;

    public FakeStoreDataInitializer(RestClient fakeStoreRestClient,
                                    ProductRepository productRepository,
                                    JdbcTemplate jdbcTemplate) {
        this.fakeStoreRestClient = fakeStoreRestClient;
        this.productRepository = productRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("Checking Fake Store API seed data...");

        List<ExternalProductDto> externalProducts;
        try {
            externalProducts = fakeStoreRestClient.get()
                .uri("/products")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
        } catch (Exception ex) {
            log.warn("Could not fetch products from Fake Store API on startup: {}. Existing DB records remain intact.",
                ex.getMessage());
            return;
        }

        if (externalProducts == null || externalProducts.isEmpty()) {
            log.warn("Fake Store API returned no products to import.");
            return;
        }

        int inserted = 0;
        for (ExternalProductDto product : externalProducts) {
            if (product.id() == null || productRepository.existsById(product.id())) {
                continue;
            }
            BigDecimal rate = (product.rating() != null && product.rating().rate() != null)
                ? product.rating().rate()
                : BigDecimal.ZERO;
            Integer count = (product.rating() != null && product.rating().count() != null)
                ? product.rating().count()
                : 0;

            jdbcTemplate.update(
                INSERT_SQL,
                product.id(),
                product.title(),
                product.price(),
                product.description(),
                product.category(),
                product.image(),
                rate,
                count
            );
            inserted++;
        }

        log.info("Fake Store API initialization complete. Inserted {} new product(s); total records in DB: {}.",
            inserted, productRepository.count());
    }
}
