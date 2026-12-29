package com.fakestore.backend.dto;

import java.math.BigDecimal;

/**
 * DTO matching the JSON payload returned by https://fakestoreapi.com/products.
 */
public record ExternalProductDto(
    Long id,
    String title,
    BigDecimal price,
    String description,
    String category,
    String image,
    ExternalRatingDto rating
) {
    public record ExternalRatingDto(BigDecimal rate, Integer count) {
    }
}
