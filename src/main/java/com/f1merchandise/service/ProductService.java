package com.f1merchandise.service;

import com.f1merchandise.dto.request.CreateProductRequest;
import com.f1merchandise.dto.request.UpdateProductRequest;
import com.f1merchandise.dto.request.UpdateStockRequest;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.ProductResponse;

/**
 * Service interface for product management operations.
 */
public interface ProductService {

    /**
     * Finds a product by its ID.
     *
     * @param id the product ID
     * @return the product response with team and category info
     */
    ProductResponse findById(Long id);

    /**
     * Finds all products with pagination and optional filters.
     *
     * @param page       the page number (0-indexed)
     * @param size       the page size
     * @param teamId     optional team ID filter
     * @param categoryId optional category ID filter
     * @param isActive   optional active status filter
     * @param inStock    optional in-stock filter (stock > 0)
     * @param search     optional search keyword for name
     * @return a paginated response containing products
     */
    PaginatedResponse<ProductResponse> findAll(int page, int size, Long teamId, Long categoryId,
                                               Boolean isActive, Boolean inStock, String search);

    /**
     * Creates a new product.
     *
     * @param request the create request containing product data
     * @return the created product response
     */
    ProductResponse create(CreateProductRequest request);

    /**
     * Updates an existing product.
     *
     * @param id      the product ID to update
     * @param request the update request containing new product data
     * @return the updated product response
     */
    ProductResponse update(Long id, UpdateProductRequest request);

    /**
     * Updates the stock of an existing product.
     *
     * @param id      the product ID
     * @param request the stock update request
     * @return the updated product response
     */
    ProductResponse updateStock(Long id, UpdateStockRequest request);

    /**
     * Deletes a product by its ID.
     *
     * @param id the product ID to delete
     */
    void delete(Long id);
}
