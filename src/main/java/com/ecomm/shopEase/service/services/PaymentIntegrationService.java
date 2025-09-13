package com.ecomm.shopEase.service.services;


import com.ecomm.shopEase.entity.Payment;

import java.util.List;

/**
 * Service interface for handling external payment gateway integrations.
 */
public interface PaymentIntegrationService {

    /**
     * Initiates a payment request to an external payment gateway.
     * @param orderId ID of the order
     * @param amount Amount to be paid
     * @return Payment transaction reference or token
     */
    String initiatePayment(Long orderId, Double amount);

    /**
     * Verifies payment status from the external gateway.
     * @param transactionId Unique transaction ID from payment gateway
     * @return Status string (e.g., SUCCESS, FAILED, PENDING)
     */
    String verifyPayment(String transactionId);

    /**
     * Refunds a payment through the external payment gateway.
     * @param payment Payment entity to refund
     * @return Boolean indicating refund success
     */
    boolean refundPayment(Payment payment);

    /**
     * Cancels a payment transaction from the gateway (if supported).
     * @param transactionId Transaction ID to cancel
     * @return Boolean indicating cancellation success
     */
    boolean cancelPayment(String transactionId);

    List<Payment> getAllPayments();
}
