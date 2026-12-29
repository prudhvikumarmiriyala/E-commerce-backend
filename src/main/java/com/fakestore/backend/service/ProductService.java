package com.fakestore.backend.service;

import com.fakestore.backend.dto.PagedProductResponseDto;
import com.fakestore.backend.dto.ProductPatchRequestDto;
import com.fakestore.backend.dto.ProductRequestDto;
import com.fakestore.backend.dto.ProductResponseDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business logic contract for product management.
 */
public interface ProductService {

    List<ProductResponseDto> getAllProducts();

    PagedProductResponseDto getProductsPaged(int page, int size, String sortBy, String sortDir);

    ProductResponseDto getProductById(Long id);

    ProductResponseDto createProduct(ProductRequestDto requestDto);

    ProductResponseDto updateProduct(Long id, ProductRequestDto requestDto);

    ProductResponseDto patchProduct(Long id, ProductPatchRequestDto patchDto);

    void deleteProduct(Long id);

    List<ProductResponseDto> searchByPartialTitle(String title);

    List<ProductResponseDto> searchByExactTitle(String title);

    List<ProductResponseDto> searchByExactPrice(BigDecimal price);

    List<ProductResponseDto> searchByTitleAndPrice(String title, BigDecimal price);

    List<ProductResponseDto> filterByCategory(String category);

    List<ProductResponseDto> filterByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
}
