package com.f1merchandise.service;

import com.f1merchandise.dto.request.CreateCategoryRequest;
import com.f1merchandise.dto.request.UpdateCategoryRequest;
import com.f1merchandise.dto.response.CategoryResponse;
import com.f1merchandise.dto.response.PaginatedResponse;

/**
 * Service interface for category management operations.
 */
public interface CategoryService {

    /**
     * Finds a category by its ID.
     *
     * @param id the category ID
     * @return the category response
     */
    CategoryResponse findById(Long id);

    /**
     * Finds all categories with pagination.
     *
     * @param page the page number (0-indexed)
     * @param size the page size
     * @return a paginated response containing categories
     */
    PaginatedResponse<CategoryResponse> findAll(int page, int size);

    /**
     * Creates a new category.
     *
     * @param request the create request containing category data
     * @return the created category response
     */
    CategoryResponse create(CreateCategoryRequest request);

    /**
     * Updates an existing category.
     *
     * @param id      the category ID to update
     * @param request the update request containing new category data
     * @return the updated category response
     */
    CategoryResponse update(Long id, UpdateCategoryRequest request);

    /**
     * Deletes a category by its ID.
     * Throws an exception if the category has associated products.
     *
     * @param id the category ID to delete
     */
    void delete(Long id);
}
