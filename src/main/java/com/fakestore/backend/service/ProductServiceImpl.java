package com.fakestore.backend.service;

import com.fakestore.backend.dto.PagedProductResponseDto;
import com.fakestore.backend.dto.ProductPatchRequestDto;
import com.fakestore.backend.dto.ProductRequestDto;
import com.fakestore.backend.dto.ProductResponseDto;
import com.fakestore.backend.entity.Product;
import com.fakestore.backend.entity.Rating;
import com.fakestore.backend.exception.BadRequestException;
import com.fakestore.backend.exception.ResourceNotFoundException;
import com.fakestore.backend.mapper.ProductMapper;
import com.fakestore.backend.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Default implementation of {@link ProductService}.
 * Enforces business rules, input sanity checks, pagination limits,
 * and transactional boundaries.
 */
@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "id", "title", "price", "category", "rating.rate", "rating.count"
    );

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public List<ProductResponseDto> getAllProducts() {
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
            .stream()
            .map(productMapper::toResponseDto)
            .toList();
    }

    @Override
    public PagedProductResponseDto getProductsPaged(int page, int size, String sortBy, String sortDir) {
        if (page < 0) {
            throw new BadRequestException("Page index must be 0 or greater");
        }
        if (size < 1 || size > 100) {
            throw new BadRequestException("Page size must be between 1 and 100");
        }
        String resolvedSortBy = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(resolvedSortBy)) {
            throw new BadRequestException("Unsupported sort field: " + resolvedSortBy
                + ". Allowed fields: " + ALLOWED_SORT_FIELDS);
        }
        Sort.Direction direction;
        if ("desc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.DESC;
        } else if (sortDir == null || sortDir.isBlank() || "asc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.ASC;
        } else {
            throw new BadRequestException("Sort direction must be 'asc' or 'desc'");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, resolvedSortBy));
        Page<Product> productPage = productRepository.findAll(pageable);

        List<ProductResponseDto> content = productPage.getContent()
            .stream()
            .map(productMapper::toResponseDto)
            .toList();

        return new PagedProductResponseDto(
            content,
            productPage.getNumber(),
            productPage.getSize(),
            productPage.getTotalElements(),
            productPage.getTotalPages(),
            productPage.isFirst(),
            productPage.isLast()
        );
    }

    @Override
    public ProductResponseDto getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return productMapper.toResponseDto(product);
    }

    @Override
    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto requestDto) {
        Product product = productMapper.toEntity(requestDto);
        Product saved = productRepository.save(product);
        return productMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ProductResponseDto updateProduct(Long id, ProductRequestDto requestDto) {
        Product existing = findProductOrThrow(id);
        existing.setTitle(requestDto.title().trim());
        existing.setPrice(requestDto.price());
        existing.setDescription(requestDto.description().trim());
        existing.setCategory(requestDto.category().trim());
        existing.setImage(requestDto.image().trim());
        existing.setRating(new Rating(requestDto.rating().rate(), requestDto.rating().count()));

        Product updated = productRepository.save(existing);
        return productMapper.toResponseDto(updated);
    }

    @Override
    @Transactional
    public ProductResponseDto patchProduct(Long id, ProductPatchRequestDto patchDto) {
        if (patchDto.title() == null && patchDto.price() == null
            && patchDto.description() == null && patchDto.category() == null
            && patchDto.image() == null && patchDto.rating() == null) {
            throw new BadRequestException("At least one field must be provided for partial update");
        }

        Product existing = findProductOrThrow(id);
        if (patchDto.title() != null) {
            String trimmedTitle = patchDto.title().trim();
            if (trimmedTitle.isEmpty()) {
                throw new BadRequestException("Title must not be blank");
            }
            existing.setTitle(trimmedTitle);
        }
        if (patchDto.price() != null) {
            existing.setPrice(patchDto.price());
        }
        if (patchDto.description() != null) {
            String trimmedDesc = patchDto.description().trim();
            if (trimmedDesc.isEmpty()) {
                throw new BadRequestException("Description must not be blank");
            }
            existing.setDescription(trimmedDesc);
        }
        if (patchDto.category() != null) {
            String trimmedCategory = patchDto.category().trim();
            if (trimmedCategory.isEmpty()) {
                throw new BadRequestException("Category must not be blank");
            }
            existing.setCategory(trimmedCategory);
        }
        if (patchDto.image() != null) {
            String trimmedImage = patchDto.image().trim();
            if (trimmedImage.isEmpty()) {
                throw new BadRequestException("Image URL must not be blank");
            }
            existing.setImage(trimmedImage);
        }
        if (patchDto.rating() != null) {
            existing.setRating(new Rating(patchDto.rating().rate(), patchDto.rating().count()));
        }

        Product updated = productRepository.save(existing);
        return productMapper.toResponseDto(updated);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product existing = findProductOrThrow(id);
        productRepository.delete(existing);
    }

    @Override
    public List<ProductResponseDto> searchByPartialTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Query parameter 'title' must not be blank");
        }
        return productRepository.findByTitleContainingIgnoreCase(title.trim())
            .stream()
            .map(productMapper::toResponseDto)
            .toList();
    }

    @Override
    public List<ProductResponseDto> searchByExactTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Query parameter 'title' must not be blank");
        }
        return productRepository.findByTitleIgnoreCase(title.trim())
            .stream()
            .map(productMapper::toResponseDto)
            .toList();
    }

    @Override
    public List<ProductResponseDto> searchByExactPrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Price must be greater than 0");
        }
        return productRepository.findByPrice(price)
            .stream()
            .map(productMapper::toResponseDto)
            .toList();
    }

    @Override
    public List<ProductResponseDto> searchByTitleAndPrice(String title, BigDecimal price) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Query parameter 'title' must not be blank");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Price must be greater than 0");
        }
        return productRepository.findByTitleIgnoreCaseAndPrice(title.trim(), price)
            .stream()
            .map(productMapper::toResponseDto)
            .toList();
    }

    @Override
    public List<ProductResponseDto> filterByCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new BadRequestException("Category must not be blank");
        }
        return productRepository.findByCategoryIgnoreCase(category.trim())
            .stream()
            .map(productMapper::toResponseDto)
            .toList();
    }

    @Override
    public List<ProductResponseDto> filterByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null || maxPrice == null) {
            throw new BadRequestException("Both 'min' and 'max' price parameters are required");
        }
        if (minPrice.compareTo(BigDecimal.ZERO) < 0 || maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Price range values must be non-negative");
        }
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("'min' price must not be greater than 'max' price");
        }
        return productRepository.findByPriceBetweenOrderByPriceAsc(minPrice, maxPrice)
            .stream()
            .map(productMapper::toResponseDto)
            .toList();
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }
}
