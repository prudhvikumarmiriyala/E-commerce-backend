package com.fakestore.backend.dto;

import java.math.BigDecimal;

/**
 * Response DTO returned to API consumers.
 */
public record ProductResponseDto(
    Long id,
    String title,
    BigDecimal price,
    String description,
    String category,
    String image,
    RatingDto rating
) {
}
