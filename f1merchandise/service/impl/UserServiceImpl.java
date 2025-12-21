package com.f1merchandise.service.impl;

import com.f1merchandise.dto.request.CreateUserRequest;
import com.f1merchandise.dto.request.UpdateUserRequest;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.UserResponse;
import com.f1merchandise.enums.UserRole;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.User;
import com.f1merchandise.repository.UserRepository;
import com.f1merchandise.service.UserService;
import com.f1merchandise.util.PasswordUtil;
import com.f1merchandise.util.ValidationUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the UserService interface.
 * Handles business logic for user management operations.
 */
public class UserServiceImpl implements UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;

    /**
     * Constructs a new UserServiceImpl with the given repository.
     *
     * @param userRepository the user repository for data access
     */
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse findById(Long id) {
        ValidationUtil.validatePositive(id, "User ID");

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        return mapToUserResponse(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse<UserResponse> findAll(int page, int size, UserRole role, Boolean isActive, String search) {
        // Validate pagination parameters
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 10;
        }

        // Get users with filters
        List<User> users = userRepository.findAllWithFilters(page, size, role, isActive, search);

        // Get total count for pagination
        long totalElements = userRepository.countWithFilters(role, isActive, search);

        // Map to response DTOs
        List<UserResponse> userResponses = users.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(userResponses, page, size, totalElements);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse create(CreateUserRequest request) {
        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");
        ValidationUtil.validateNotBlank(request.getEmail(), "Email");
        ValidationUtil.validateNotBlank(request.getPassword(), "Password");
        ValidationUtil.validateNotBlank(request.getRole(), "Role");

        // Validate email format
        ValidationUtil.validateEmail(request.getEmail());

        // Validate password length
        ValidationUtil.validateMinLength(request.getPassword(), MIN_PASSWORD_LENGTH, "Password");

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already exists");
        }

        // Parse and validate role
        UserRole userRole = parseUserRole(request.getRole());

        // Create user entity
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(PasswordUtil.hashPassword(request.getPassword()));
        user.setRole(userRole);
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setIsActive(true);

        // Save to database
        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse update(Long id, UpdateUserRequest request) {
        ValidationUtil.validatePositive(id, "User ID");

        // Find existing user
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");
        ValidationUtil.validateNotBlank(request.getEmail(), "Email");
        ValidationUtil.validateNotBlank(request.getRole(), "Role");

        // Validate email format
        ValidationUtil.validateEmail(request.getEmail());

        // Check if email is being changed and if new email already exists
        if (!existingUser.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmailExcludingId(request.getEmail(), id)) {
            throw new ValidationException("Email already exists");
        }

        // Parse and validate role
        UserRole userRole = parseUserRole(request.getRole());

        // Update fields
        existingUser.setName(request.getName());
        existingUser.setEmail(request.getEmail());
        existingUser.setRole(userRole);
        existingUser.setPhone(request.getPhone());
        existingUser.setAddress(request.getAddress());

        if (request.getIsActive() != null) {
            existingUser.setIsActive(request.getIsActive());
        }

        // Save updates
        User updatedUser = userRepository.update(existingUser);

        return mapToUserResponse(updatedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id, Long currentUserId) {
        ValidationUtil.validatePositive(id, "User ID");

        // Check if user is trying to delete themselves
        if (id.equals(currentUserId)) {
            throw new ValidationException("Cannot delete your own account");
        }

        // Check if user exists
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        // Delete user
        userRepository.deleteById(id);
    }

    /**
     * Parses a string role value to UserRole enum.
     *
     * @param roleString the role string to parse
     * @return the UserRole enum value
     * @throws ValidationException if the role is invalid
     */
    private UserRole parseUserRole(String roleString) {
        try {
            return UserRole.fromString(roleString);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException("Invalid role. Must be 'admin' or 'customer'");
        }
    }

    /**
     * Maps a User entity to a UserResponse DTO.
     *
     * @param user the User entity
     * @return the UserResponse DTO
     */
    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name().toLowerCase(),
                user.getPhone(),
                user.getAddress(),
                user.getIsActive(),
                user.getCreatedAt()
        );
    }
}
