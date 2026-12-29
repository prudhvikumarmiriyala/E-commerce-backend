package com.fakestore.backend.mapper;

import com.fakestore.backend.dto.ProductRequestDto;
import com.fakestore.backend.dto.ProductResponseDto;
import com.fakestore.backend.dto.RatingDto;
import com.fakestore.backend.entity.Product;
import com.fakestore.backend.entity.Rating;
import org.springframework.stereotype.Component;

/**
 * Converts between JPA entities and API DTOs.
 */
@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDto dto) {
        Rating rating = new Rating(dto.rating().rate(), dto.rating().count());
        return new Product(
            null,
            dto.title().trim(),
            dto.price(),
            dto.description().trim(),
            dto.category().trim(),
            dto.image().trim(),
            rating
        );
    }

    public ProductResponseDto toResponseDto(Product product) {
        RatingDto ratingDto = null;
        if (product.getRating() != null) {
            ratingDto = new RatingDto(product.getRating().getRate(), product.getRating().getCount());
        }
        return new ProductResponseDto(
            product.getId(),
            product.getTitle(),
            product.getPrice(),
            product.getDescription(),
            product.getCategory(),
            product.getImage(),
            ratingDto
        );
    }
}
