package com.fakestore.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO representing a product rating (0.0 to 5.0 with non-negative vote count).
 */
public record RatingDto(
    @NotNull(message = "Rating rate is required")
    @DecimalMin(value = "0.0", message = "Rating rate must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Rating rate must not exceed 5.0")
    BigDecimal rate,

    @NotNull(message = "Rating count is required")
    @Min(value = 0, message = "Rating count must be non-negative")
    Integer count
) {
}
