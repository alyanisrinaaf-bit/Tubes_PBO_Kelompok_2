package com.f1merchandise.service.impl;

import com.f1merchandise.dto.request.CreateCategoryRequest;
import com.f1merchandise.dto.request.UpdateCategoryRequest;
import com.f1merchandise.dto.response.CategoryResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.Category;
import com.f1merchandise.repository.CategoryRepository;
import com.f1merchandise.service.CategoryService;
import com.f1merchandise.util.ValidationUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the CategoryService interface.
 * Handles business logic for category management operations.
 */
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Constructs a new CategoryServiceImpl with the given repository.
     *
     * @param categoryRepository the category repository for data access
     */
    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CategoryResponse findById(Long id) {
        ValidationUtil.validatePositive(id, "Category ID");

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        int productCount = categoryRepository.countProductsByCategoryId(id);
        return mapToCategoryResponse(category, productCount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse<CategoryResponse> findAll(int page, int size) {
        // Validate pagination parameters
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 10;
        }

        // Get categories
        List<Category> categories = categoryRepository.findAll(page, size);

        // Get total count for pagination
        long totalElements = categoryRepository.count();

        // Map to response DTOs with product counts
        List<CategoryResponse> categoryResponses = categories.stream()
                .map(category -> {
                    int productCount = categoryRepository.countProductsByCategoryId(category.getId());
                    return mapToCategoryResponse(category, productCount);
                })
                .collect(Collectors.toList());

        return new PaginatedResponse<>(categoryResponses, page, size, totalElements);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CategoryResponse create(CreateCategoryRequest request) {
        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");

        // Generate or use provided slug
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = ValidationUtil.generateSlug(request.getName());
        }

        // Check if slug already exists
        if (categoryRepository.existsBySlug(slug)) {
            throw new ValidationException("Slug already exists. Please use a different name or provide a unique slug.");
        }

        // Create category entity
        Category category = new Category();
        category.setName(request.getName());
        category.setSlug(slug);
        category.setDescription(request.getDescription());
        category.setIsActive(true);

        // Save to database
        Category savedCategory = categoryRepository.save(category);

        return mapToCategoryResponse(savedCategory, 0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CategoryResponse update(Long id, UpdateCategoryRequest request) {
        ValidationUtil.validatePositive(id, "Category ID");

        // Find existing category
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");

        // Generate or use provided slug
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = ValidationUtil.generateSlug(request.getName());
        }

        // Check if slug is being changed and if new slug already exists
        if (!existingCategory.getSlug().equals(slug) && categoryRepository.existsBySlugExcludingId(slug, id)) {
            throw new ValidationException("Slug already exists. Please use a different name or provide a unique slug.");
        }

        // Update fields
        existingCategory.setName(request.getName());
        existingCategory.setSlug(slug);
        existingCategory.setDescription(request.getDescription());

        if (request.getIsActive() != null) {
            existingCategory.setIsActive(request.getIsActive());
        }

        // Save updates
        Category updatedCategory = categoryRepository.update(existingCategory);

        int productCount = categoryRepository.countProductsByCategoryId(id);
        return mapToCategoryResponse(updatedCategory, productCount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) {
        ValidationUtil.validatePositive(id, "Category ID");

        // Check if category exists
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        // Check if category has associated products
        int productCount = categoryRepository.countProductsByCategoryId(id);
        if (productCount > 0) {
            throw new ValidationException(
                    "Cannot delete category '" + category.getName() + "' because it has " + productCount + " associated product(s). " +
                    "Please remove or reassign the products first."
            );
        }

        // Delete category
        categoryRepository.deleteById(id);
    }

    /**
     * Maps a Category entity to a CategoryResponse DTO.
     *
     * @param category     the Category entity
     * @param productCount the count of products associated with the category
     * @return the CategoryResponse DTO
     */
    private CategoryResponse mapToCategoryResponse(Category category, int productCount) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getIsActive(),
                productCount,
                category.getCreatedAt()
        );
    }
}
