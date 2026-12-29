package com.fakestore.backend.controller;

import com.fakestore.backend.dto.PagedProductResponseDto;
import com.fakestore.backend.dto.ProductPatchRequestDto;
import com.fakestore.backend.dto.ProductRequestDto;
import com.fakestore.backend.dto.ProductResponseDto;
import com.fakestore.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST API controller exposing CRUD, search, filter, and pagination endpoints
 * for Fake Store products under {@code /api/products}.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/paged")
    public ResponseEntity<PagedProductResponseDto> getProductsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(productService.getProductsPaged(page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponseDto> createProduct(@Valid @RequestBody ProductRequestDto requestDto) {
        ProductResponseDto created = productService.createProduct(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(@PathVariable Long id,
                                                            @Valid @RequestBody ProductRequestDto requestDto) {
        return ResponseEntity.ok(productService.updateProduct(id, requestDto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponseDto> patchProduct(@PathVariable Long id,
                                                           @Valid @RequestBody ProductPatchRequestDto patchDto) {
        return ResponseEntity.ok(productService.patchProduct(id, patchDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/partial")
    public ResponseEntity<List<ProductResponseDto>> searchByPartialTitle(@RequestParam String title) {
        return ResponseEntity.ok(productService.searchByPartialTitle(title));
    }

    @GetMapping("/search/exact")
    public ResponseEntity<List<ProductResponseDto>> searchByExactTitle(@RequestParam String title) {
        return ResponseEntity.ok(productService.searchByExactTitle(title));
    }

    @GetMapping("/search/price")
    public ResponseEntity<List<ProductResponseDto>> searchByExactPrice(@RequestParam BigDecimal price) {
        return ResponseEntity.ok(productService.searchByExactPrice(price));
    }

    @GetMapping("/search/title-and-price")
    public ResponseEntity<List<ProductResponseDto>> searchByTitleAndPrice(@RequestParam String title,
                                                                          @RequestParam BigDecimal price) {
        return ResponseEntity.ok(productService.searchByTitleAndPrice(title, price));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponseDto>> filterByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.filterByCategory(category));
    }

    @GetMapping("/filter/price-range")
    public ResponseEntity<List<ProductResponseDto>> filterByPriceRange(@RequestParam BigDecimal min,
                                                                       @RequestParam BigDecimal max) {
        return ResponseEntity.ok(productService.filterByPriceRange(min, max));
    }
}
