package com.f1merchandise.service.impl;

import com.f1merchandise.dto.response.PaymentResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.enums.PaymentMethod;
import com.f1merchandise.enums.PaymentStatus;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.Payment;
import com.f1merchandise.repository.PaymentRepository;
import com.f1merchandise.service.PaymentService;
import com.f1merchandise.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the PaymentService interface.
 * Handles business logic for payment management operations.
 */
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    /**
     * Constructs a new PaymentServiceImpl with the given repository.
     *
     * @param paymentRepository the payment repository for data access
     */
    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaymentResponse findById(Long id) {
        ValidationUtil.validatePositive(id, "Payment ID");

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id));

        return mapToPaymentResponse(payment);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse<PaymentResponse> findAll(int page, int size, String statusStr, 
                                                       String methodStr, String search) {
        // Validate pagination parameters
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 10;
        }

        // Parse status if provided
        PaymentStatus status = null;
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                status = PaymentStatus.fromString(statusStr);
            } catch (IllegalArgumentException exception) {
                throw new ValidationException("Invalid payment status: " + statusStr);
            }
        }

        // Parse method if provided
        PaymentMethod method = null;
        if (methodStr != null && !methodStr.isBlank()) {
            try {
                method = PaymentMethod.fromString(methodStr);
            } catch (IllegalArgumentException exception) {
                throw new ValidationException("Invalid payment method: " + methodStr);
            }
        }

        // Get payments with filters
        List<Payment> payments = paymentRepository.findAll(page, size, status, method, search);

        // Get total count
        long totalElements = paymentRepository.count(status, method, search);

        // Map to response DTOs
        List<PaymentResponse> paymentResponses = payments.stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(paymentResponses, page, size, totalElements);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaymentResponse verify(Long id, Long verifiedBy) {
        ValidationUtil.validatePositive(id, "Payment ID");
        ValidationUtil.validatePositive(verifiedBy, "Verified By User ID");

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id));

        // Validate current status is PENDING
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ValidationException("Cannot verify payment. Current status is '" + 
                    payment.getStatus().getDatabaseValue() + "'. Only PENDING payments can be verified.");
        }

        // Update payment
        LocalDateTime now = LocalDateTime.now();
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(now);
        payment.setVerifiedAt(now);
        payment.setVerifiedBy(verifiedBy);

        Payment updatedPayment = paymentRepository.update(payment);

        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaymentResponse reject(Long id, Long verifiedBy) {
        ValidationUtil.validatePositive(id, "Payment ID");
        ValidationUtil.validatePositive(verifiedBy, "Verified By User ID");

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", id));

        // Validate current status is PENDING
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ValidationException("Cannot reject payment. Current status is '" + 
                    payment.getStatus().getDatabaseValue() + "'. Only PENDING payments can be rejected.");
        }

        // Update payment
        payment.setStatus(PaymentStatus.FAILED);
        payment.setVerifiedAt(LocalDateTime.now());
        payment.setVerifiedBy(verifiedBy);

        Payment updatedPayment = paymentRepository.update(payment);

        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Maps a Payment entity to a PaymentResponse DTO.
     *
     * @param payment the Payment entity
     * @return the PaymentResponse DTO
     */
    private PaymentResponse mapToPaymentResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setPaymentMethod(payment.getPaymentMethod().getDatabaseValue());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus().getDatabaseValue());
        response.setPaymentProof(payment.getPaymentProof());
        response.setPaidAt(payment.getPaidAt());
        response.setVerifiedAt(payment.getVerifiedAt());
        response.setVerifiedByName(paymentRepository.findVerifierName(payment.getVerifiedBy()));
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());

        // Order info
        response.setOrderId(payment.getOrderId());
        response.setOrderNumber(payment.getOrderNumber());
        response.setOrderTotalAmount(payment.getOrderTotalAmount());

        // Customer info
        response.setCustomerId(payment.getCustomerId());
        response.setCustomerName(payment.getCustomerName());
        response.setCustomerEmail(payment.getCustomerEmail());

        return response;
    }
}
