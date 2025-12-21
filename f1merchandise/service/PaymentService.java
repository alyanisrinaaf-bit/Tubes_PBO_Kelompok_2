package com.f1merchandise.service;

import com.f1merchandise.dto.response.PaymentResponse;
import com.f1merchandise.dto.response.PaginatedResponse;

/**
 * Service interface for payment management operations.
 */
public interface PaymentService {

    /**
     * Finds a payment by its ID.
     *
     * @param id the payment ID
     * @return the payment response
     */
    PaymentResponse findById(Long id);

    /**
     * Finds all payments with optional filters and pagination.
     *
     * @param page   the page number (0-indexed)
     * @param size   the page size
     * @param status optional status filter (string value)
     * @param method optional payment method filter (string value)
     * @param search optional search term for order number
     * @return a paginated response containing payments
     */
    PaginatedResponse<PaymentResponse> findAll(int page, int size, String status, String method, String search);

    /**
     * Verifies a pending payment.
     * Sets status to PAID and records verification info.
     *
     * @param id         the payment ID
     * @param verifiedBy the ID of the admin who verified
     * @return the updated payment response
     */
    PaymentResponse verify(Long id, Long verifiedBy);

    /**
     * Rejects a pending payment.
     * Sets status to FAILED and records verification info.
     *
     * @param id         the payment ID
     * @param verifiedBy the ID of the admin who rejected
     * @return the updated payment response
     */
    PaymentResponse reject(Long id, Long verifiedBy);
}
