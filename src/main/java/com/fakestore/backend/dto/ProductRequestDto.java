package com.fakestore.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

/**
 * Validated request payload for creating (POST) or fully replacing (PUT) a product.
 * Intentionally excludes {@code id} to prevent client-controlled ID over-posting.
 */
public record ProductRequestDto(
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    String title,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    BigDecimal price,

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    String description,

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category must not exceed 100 characters")
    String category,

    @NotBlank(message = "Image URL is required")
    @Size(max = 1024, message = "Image URL must not exceed 1024 characters")
    @URL(message = "Image URL must be a valid URL")
    String image,

    @NotNull(message = "Rating is required")
    @Valid
    RatingDto rating
) {
}
