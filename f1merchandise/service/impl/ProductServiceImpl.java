package com.f1merchandise.service.impl;

import com.f1merchandise.dto.request.CreateProductRequest;
import com.f1merchandise.dto.request.UpdateProductRequest;
import com.f1merchandise.dto.request.UpdateStockRequest;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.ProductResponse;
import com.f1merchandise.dto.response.ProductResponse.CategoryInfo;
import com.f1merchandise.dto.response.ProductResponse.TeamInfo;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.Category;
import com.f1merchandise.model.Product;
import com.f1merchandise.model.Team;
import com.f1merchandise.repository.CategoryRepository;
import com.f1merchandise.repository.ProductRepository;
import com.f1merchandise.repository.TeamRepository;
import com.f1merchandise.service.ProductService;
import com.f1merchandise.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of the ProductService interface.
 * Handles business logic for product management operations.
 */
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final TeamRepository teamRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Constructs a new ProductServiceImpl with the given repositories.
     *
     * @param productRepository  the product repository for data access
     * @param teamRepository     the team repository for team lookups
     * @param categoryRepository the category repository for category lookups
     */
    public ProductServiceImpl(ProductRepository productRepository, 
                              TeamRepository teamRepository,
                              CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.teamRepository = teamRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductResponse findById(Long id) {
        ValidationUtil.validatePositive(id, "Product ID");

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        return mapToProductResponse(product);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse<ProductResponse> findAll(int page, int size, Long teamId, Long categoryId,
                                                      Boolean isActive, Boolean inStock, String search) {
        // Validate pagination parameters
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 10;
        }

        // Get products with filters
        List<Product> products = productRepository.findAll(page, size, teamId, categoryId, isActive, inStock, search);

        // Get total count for pagination
        long totalElements = productRepository.count(teamId, categoryId, isActive, inStock, search);

        // Map to response DTOs with team and category info
        List<ProductResponse> productResponses = products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(productResponses, page, size, totalElements);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductResponse create(CreateProductRequest request) {
        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");
        ValidationUtil.validateNotNull(request.getPrice(), "Price");
        ValidationUtil.validateNotNull(request.getStock(), "Stock");

        // Validate price
        if (request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Price must be greater than or equal to 0");
        }

        // Validate stock
        if (request.getStock() < 0) {
            throw new ValidationException("Stock must be greater than or equal to 0");
        }

        // Validate team if provided
        if (request.getTeamId() != null) {
            teamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new ValidationException("Team with ID " + request.getTeamId() + " not found"));
        }

        // Validate category if provided
        if (request.getCategoryId() != null) {
            if (!categoryRepository.existsById(request.getCategoryId())) {
                throw new ValidationException("Category with ID " + request.getCategoryId() + " not found");
            }
        }

        // Generate or use provided slug
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = ValidationUtil.generateSlug(request.getName());
        }

        // Check if slug already exists
        if (productRepository.existsBySlug(slug)) {
            throw new ValidationException("Slug already exists. Please use a different name or provide a unique slug.");
        }

        // Create product entity
        Product product = new Product();
        product.setTeamId(request.getTeamId());
        product.setCategoryId(request.getCategoryId());
        product.setName(request.getName());
        product.setSlug(slug);
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImage(request.getImage());
        product.setIsActive(true);

        // Save to database
        Product savedProduct = productRepository.save(product);

        return mapToProductResponse(savedProduct);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductResponse update(Long id, UpdateProductRequest request) {
        ValidationUtil.validatePositive(id, "Product ID");

        // Find existing product
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");
        ValidationUtil.validateNotNull(request.getPrice(), "Price");
        ValidationUtil.validateNotNull(request.getStock(), "Stock");

        // Validate price
        if (request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Price must be greater than or equal to 0");
        }

        // Validate stock
        if (request.getStock() < 0) {
            throw new ValidationException("Stock must be greater than or equal to 0");
        }

        // Validate team if provided
        if (request.getTeamId() != null) {
            teamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new ValidationException("Team with ID " + request.getTeamId() + " not found"));
        }

        // Validate category if provided
        if (request.getCategoryId() != null) {
            if (!categoryRepository.existsById(request.getCategoryId())) {
                throw new ValidationException("Category with ID " + request.getCategoryId() + " not found");
            }
        }

        // Generate or use provided slug
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = ValidationUtil.generateSlug(request.getName());
        }

        // Check if slug is being changed and if new slug already exists
        if (!existingProduct.getSlug().equals(slug) && productRepository.existsBySlugExcludingId(slug, id)) {
            throw new ValidationException("Slug already exists. Please use a different name or provide a unique slug.");
        }

        // Update fields
        existingProduct.setTeamId(request.getTeamId());
        existingProduct.setCategoryId(request.getCategoryId());
        existingProduct.setName(request.getName());
        existingProduct.setSlug(slug);
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setStock(request.getStock());
        existingProduct.setImage(request.getImage());

        if (request.getIsActive() != null) {
            existingProduct.setIsActive(request.getIsActive());
        }

        // Save updates
        Product updatedProduct = productRepository.update(existingProduct);

        return mapToProductResponse(updatedProduct);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductResponse updateStock(Long id, UpdateStockRequest request) {
        ValidationUtil.validatePositive(id, "Product ID");

        // Validate stock
        ValidationUtil.validateNotNull(request.getStock(), "Stock");
        if (request.getStock() < 0) {
            throw new ValidationException("Stock must be greater than or equal to 0");
        }

        // Check if product exists
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        // Update stock
        productRepository.updateStock(id, request.getStock());

        // Refresh product data
        existingProduct.setStock(request.getStock());

        return mapToProductResponse(existingProduct);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) {
        ValidationUtil.validatePositive(id, "Product ID");

        // Check if product exists
        productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        // Delete product
        productRepository.deleteById(id);
    }

    /**
     * Maps a Product entity to a ProductResponse DTO.
     *
     * @param product the Product entity
     * @return the ProductResponse DTO
     */
    private ProductResponse mapToProductResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setSlug(product.getSlug());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setImage(product.getImage());
        response.setIsActive(product.getIsActive());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        // Get team info if available
        if (product.getTeamId() != null) {
            Optional<Team> teamOptional = teamRepository.findById(product.getTeamId());
            teamOptional.ifPresent(team -> {
                response.setTeam(new TeamInfo(team.getId(), team.getName(), team.getSlug(), team.getColor()));
            });
        }

        // Get category info if available
        if (product.getCategoryId() != null) {
            Optional<Category> categoryOptional = categoryRepository.findById(product.getCategoryId());
            categoryOptional.ifPresent(category -> {
                response.setCategory(new CategoryInfo(category.getId(), category.getName(), category.getSlug()));
            });
        }

        return response;
    }
}
