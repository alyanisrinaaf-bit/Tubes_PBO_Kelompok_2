package com.f1merchandise.service;

import com.f1merchandise.dto.request.CreateUserRequest;
import com.f1merchandise.dto.request.UpdateUserRequest;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.UserResponse;
import com.f1merchandise.enums.UserRole;

/**
 * Service interface for user management operations.
 * Defines the contract for CRUD operations on users.
 */
public interface UserService {

    /**
     * Finds a user by their ID.
     *
     * @param id the user ID
     * @return the user response
     * @throws com.f1merchandise.exception.ResourceNotFoundException if user not found
     */
    UserResponse findById(Long id);

    /**
     * Finds all users with optional filtering and pagination.
     *
     * @param page     the page number (0-indexed)
     * @param size     the number of items per page
     * @param role     optional filter by role
     * @param isActive optional filter by active status
     * @param search   optional search term for name or email
     * @return the paginated response containing users
     */
    PaginatedResponse<UserResponse> findAll(int page, int size, UserRole role, Boolean isActive, String search);

    /**
     * Creates a new user.
     *
     * @param request the create user request
     * @return the created user response
     * @throws com.f1merchandise.exception.ValidationException if validation fails or email already exists
     */
    UserResponse create(CreateUserRequest request);

    /**
     * Updates an existing user.
     *
     * @param id      the user ID to update
     * @param request the update user request
     * @return the updated user response
     * @throws com.f1merchandise.exception.ResourceNotFoundException if user not found
     * @throws com.f1merchandise.exception.ValidationException if validation fails or email already exists
     */
    UserResponse update(Long id, UpdateUserRequest request);

    /**
     * Deletes a user by their ID.
     *
     * @param id            the user ID to delete
     * @param currentUserId the current authenticated user's ID (to prevent self-deletion)
     * @throws com.f1merchandise.exception.ResourceNotFoundException if user not found
     * @throws com.f1merchandise.exception.ValidationException if attempting to delete self
     */
    void delete(Long id, Long currentUserId);
}
