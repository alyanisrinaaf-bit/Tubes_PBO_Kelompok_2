package com.f1merchandise.service.impl;

import com.f1merchandise.dto.request.AddToCartRequest;
import com.f1merchandise.dto.request.UpdateCartItemRequest;
import com.f1merchandise.dto.response.CartItemResponse;
import com.f1merchandise.dto.response.CartResponse;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.CartItem;
import com.f1merchandise.model.Product;
import com.f1merchandise.repository.CartItemRepository;
import com.f1merchandise.repository.ProductRepository;
import com.f1merchandise.service.CartService;
import com.f1merchandise.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of the CartService interface.
 * Handles cart operations including adding, updating, and removing items.
 */
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    /**
     * Constructs a new CartServiceImpl.
     *
     * @param cartItemRepository the cart item repository
     * @param productRepository  the product repository
     */
    public CartServiceImpl(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CartResponse getCart(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserIdWithProduct(userId);

        List<CartItemResponse> itemResponses = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem cartItem : cartItems) {
            CartItemResponse itemResponse = mapToCartItemResponse(cartItem);
            itemResponses.add(itemResponse);
            totalAmount = totalAmount.add(itemResponse.getSubtotal());
            totalItems += cartItem.getQuantity();
        }

        return new CartResponse(itemResponses, totalItems, totalAmount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CartItemResponse addItem(Long userId, AddToCartRequest request) {
        // Validate request
        ValidationUtil.validateNotNull(request.getProductId(), "Product ID");
        ValidationUtil.validateNotNull(request.getQuantity(), "Quantity");

        if (request.getQuantity() < 1) {
            throw new ValidationException("Quantity must be at least 1");
        }

        // Find product
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ValidationException("Product not found"));

        // Check if product is active
        if (product.getIsActive() == null || !product.getIsActive()) {
            throw new ValidationException("Product is not available");
        }

        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());

        CartItem cartItem;
        if (existingItem.isPresent()) {
            // Update existing item
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();

            // Check stock
            if (newQuantity > product.getStock()) {
                throw new ValidationException("Insufficient stock. Available: " + product.getStock());
            }

            cartItem.setQuantity(newQuantity);
            cartItem = cartItemRepository.update(cartItem);
        } else {
            // Check stock for new item
            if (request.getQuantity() > product.getStock()) {
                throw new ValidationException("Insufficient stock. Available: " + product.getStock());
            }

            // Create new cart item
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setCreatedAt(LocalDateTime.now());
            cartItem.setUpdatedAt(LocalDateTime.now());

            cartItem = cartItemRepository.save(cartItem);
        }

        // Set product for response mapping
        cartItem.setProduct(product);

        return mapToCartItemResponse(cartItem);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CartItemResponse updateItem(Long userId, Long cartItemId, UpdateCartItemRequest request) {
        // Validate request
        ValidationUtil.validateNotNull(request.getQuantity(), "Quantity");

        if (request.getQuantity() < 1) {
            throw new ValidationException("Quantity must be at least 1");
        }

        // Find cart item
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", cartItemId));

        // Verify ownership
        if (!cartItem.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Cart item", cartItemId);
        }

        // Find product to check stock
        Product product = productRepository.findById(cartItem.getProductId())
                .orElseThrow(() -> new ValidationException("Product not found"));

        // Check stock
        if (request.getQuantity() > product.getStock()) {
            throw new ValidationException("Insufficient stock. Available: " + product.getStock());
        }

        // Update quantity
        cartItem.setQuantity(request.getQuantity());
        cartItem = cartItemRepository.update(cartItem);

        // Set product for response mapping
        cartItem.setProduct(product);

        return mapToCartItemResponse(cartItem);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void removeItem(Long userId, Long cartItemId) {
        // Find cart item
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", cartItemId));

        // Verify ownership
        if (!cartItem.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Cart item", cartItemId);
        }

        cartItemRepository.deleteById(cartItemId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    /**
     * Maps a CartItem to CartItemResponse.
     *
     * @param cartItem the cart item with product data
     * @return the cart item response
     */
    private CartItemResponse mapToCartItemResponse(CartItem cartItem) {
        Product product = cartItem.getProduct();
        BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        return new CartItemResponse(
                cartItem.getId(),
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getImage(),
                product.getPrice(),
                cartItem.getQuantity(),
                subtotal,
                product.getStock()
        );
    }
}
