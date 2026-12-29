package com.fakestore.backend.service;

import com.fakestore.backend.dto.PagedProductResponseDto;
import com.fakestore.backend.dto.ProductPatchRequestDto;
import com.fakestore.backend.dto.ProductRequestDto;
import com.fakestore.backend.dto.ProductResponseDto;
import com.fakestore.backend.dto.RatingDto;
import com.fakestore.backend.entity.Product;
import com.fakestore.backend.entity.Rating;
import com.fakestore.backend.exception.BadRequestException;
import com.fakestore.backend.exception.ResourceNotFoundException;
import com.fakestore.backend.mapper.ProductMapper;
import com.fakestore.backend.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    private ProductServiceImpl productService;
    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, new ProductMapper());
        sampleProduct = new Product(
            1L,
            "Fjallraven - Foldsack No. 1 Backpack",
            new BigDecimal("109.95"),
            "Your perfect pack for everyday use",
            "men's clothing",
            "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_.jpg",
            new Rating(new BigDecimal("3.9"), 120)
        );
    }

    @Test
    void getAllProductsReturnsMappedList() {
        when(productRepository.findAll(any(Sort.class))).thenReturn(List.of(sampleProduct));

        List<ProductResponseDto> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals(new BigDecimal("109.95"), result.get(0).price());
    }

    @Test
    void getProductByIdThrowsNotFoundWhenMissing() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
    }

    @Test
    void createProductSavesAndReturnsDto() {
        ProductRequestDto request = new ProductRequestDto(
            "Test Backpack",
            new BigDecimal("49.99"),
            "Durable test backpack",
            "electronics",
            "https://example.com/bag.png",
            new RatingDto(new BigDecimal("4.5"), 10)
        );
        Product saved = new Product(
            21L,
            request.title(),
            request.price(),
            request.description(),
            request.category(),
            request.image(),
            new Rating(new BigDecimal("4.5"), 10)
        );
        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductResponseDto response = productService.createProduct(request);

        assertEquals(21L, response.id());
        assertEquals("Test Backpack", response.title());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void patchProductUpdatesOnlyProvidedFields() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductPatchRequestDto patch = new ProductPatchRequestDto(
            null, new BigDecimal("99.95"), null, null, null, null
        );
        ProductResponseDto updated = productService.patchProduct(1L, patch);

        assertEquals(new BigDecimal("99.95"), updated.price());
        assertEquals("Fjallraven - Foldsack No. 1 Backpack", updated.title());
    }

    @Test
    void patchProductRejectsEmptyPayload() {
        ProductPatchRequestDto empty = new ProductPatchRequestDto(null, null, null, null, null, null);
        assertThrows(BadRequestException.class, () -> productService.patchProduct(1L, empty));
    }

    @Test
    void getProductsPagedReturnsMetadata() {
        Page<Product> page = new PageImpl<>(List.of(sampleProduct));
        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedProductResponseDto response = productService.getProductsPaged(0, 5, "price", "desc");

        assertEquals(1, response.content().size());
        assertEquals(0, response.page());
        assertTrue(response.first());
        assertTrue(response.last());
    }

    @Test
    void getProductsPagedRejectsInvalidSortField() {
        assertThrows(BadRequestException.class,
            () -> productService.getProductsPaged(0, 5, "dropTable", "asc"));
    }

    @Test
    void filterByPriceRangeRejectsMinGreaterThanMax() {
        assertThrows(BadRequestException.class,
            () -> productService.filterByPriceRange(new BigDecimal("100.00"), new BigDecimal("50.00")));
    }
}
