package com.fakestore.backend.controller;

import com.fakestore.backend.dto.ProductRequestDto;
import com.fakestore.backend.dto.ProductResponseDto;
import com.fakestore.backend.dto.RatingDto;
import com.fakestore.backend.exception.GlobalExceptionHandler;
import com.fakestore.backend.exception.ResourceNotFoundException;
import com.fakestore.backend.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private ProductResponseDto sampleDto() {
        return new ProductResponseDto(
            1L,
            "Sample Product",
            new BigDecimal("29.99"),
            "Sample Description",
            "electronics",
            "https://example.com/img.png",
            new RatingDto(new BigDecimal("4.2"), 50)
        );
    }

    @Test
    void getAllProductsReturns200() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of(sampleDto()));

        mockMvc.perform(get("/api/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("Sample Product"));
    }

    @Test
    void getProductByIdReturns404WhenNotFound() throws Exception {
        when(productService.getProductById(999L))
            .thenThrow(new ResourceNotFoundException("Product not found with id: 999"));

        mockMvc.perform(get("/api/products/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }

    @Test
    void createProductReturns201WhenValid() throws Exception {
        when(productService.createProduct(any(ProductRequestDto.class))).thenReturn(sampleDto());

        String payload = """
            {
              "title": "Sample Product",
              "price": 29.99,
              "description": "Sample Description",
              "category": "electronics",
              "image": "https://example.com/img.png",
              "rating": {
                "rate": 4.2,
                "count": 50
              }
            }
            """;

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createProductReturns400WhenInvalid() throws Exception {
        String invalidPayload = """
            {
              "title": "",
              "price": -5,
              "description": "",
              "category": "",
              "image": "not-a-url",
              "rating": {
                "rate": 6.5,
                "count": -1
              }
            }
            """;

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidPayload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.validationErrors.title").exists())
            .andExpect(jsonPath("$.validationErrors.price").exists())
            .andExpect(jsonPath("$.validationErrors.image").exists());
    }

    @Test
    void deleteProductReturns204() throws Exception {
        doNothing().when(productService).deleteProduct(21L);

        mockMvc.perform(delete("/api/products/21"))
            .andExpect(status().isNoContent());
    }
}
