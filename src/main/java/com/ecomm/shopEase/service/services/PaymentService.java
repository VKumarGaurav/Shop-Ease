package com.ecomm.shopEase.service.services;

import com.ecomm.shopEase.entity.Payment;

import java.util.List;

/**
 * Service interface for managing payments within the e-commerce system.
 */
public interface PaymentService {

    /**
     * Creates a new payment record for an order.
     * @param payment Payment details
     * @return Created Payment
     */
    Payment createPayment(Payment payment);

    /**
     * Retrieves a payment by its ID.
     * @param paymentId ID of the payment
     * @return Payment entity
     */
    Payment getPaymentById(Long paymentId);

    /**
     * Retrieves all payment records.
     * @return List of payments
     */
    List<Payment> getAllPayments();

    /**
     * Updates payment details.
     * @param paymentId ID of the payment to update
     * @param payment Updated payment details
     * @return Updated Payment
     */
    Payment updatePayment(Long paymentId, Payment payment);

    /**
     * Deletes a payment by ID.
     * @param paymentId ID of the payment
     */
    void deletePayment(Long paymentId);

    /**
     * Retrieves payment status by ID.
     * @param paymentId ID of the payment
     * @return Status string (e.g., SUCCESS, FAILED, PENDING)
     */
    String getPaymentStatus(Long paymentId);
}

