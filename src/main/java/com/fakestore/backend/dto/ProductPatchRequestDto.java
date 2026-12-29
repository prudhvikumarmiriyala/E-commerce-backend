package com.fakestore.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

/**
 * Request payload for partial updates (PATCH).
 * All fields are optional; any provided non-null field is validated.
 */
public record ProductPatchRequestDto(
    @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
    String title,

    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    BigDecimal price,

    @Size(min = 1, max = 5000, message = "Description must be between 1 and 5000 characters")
    String description,

    @Size(min = 1, max = 100, message = "Category must be between 1 and 100 characters")
    String category,

    @Size(min = 1, max = 1024, message = "Image URL must be between 1 and 1024 characters")
    @URL(message = "Image URL must be a valid URL")
    String image,

    @Valid
    RatingDto rating
) {
}
