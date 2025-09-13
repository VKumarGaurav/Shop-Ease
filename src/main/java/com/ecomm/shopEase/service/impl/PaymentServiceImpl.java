package com.ecomm.shopEase.service.impl;

import com.ecomm.shopEase.entity.Payment;
import com.ecomm.shopEase.repository.PaymentRepository;
import com.ecomm.shopEase.service.services.PaymentService;
import com.ecomm.shopEase.utility.PaymentStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Service", description = "Service layer for managing payments")
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    /**
     * Creates a new payment record for an order.
     */
    @Override
    @Operation(summary = "Create payment", description = "Creates a new payment record for an order.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid payment details")
    })
    public Payment createPayment(Payment payment) {
        log.info("Creating payment for orderId={} amount={}", payment.getOrderId(), payment.getAmount());
        payment.setStatus(PaymentStatus.PENDING); // Default status when created
        return paymentRepository.save(payment);
    }

    /**
     * Retrieves a payment by its ID.
     */
    @Override
    @Operation(summary = "Get payment by ID", description = "Fetches a payment record by its unique ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment found"),
            @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public Payment getPaymentById(Long paymentId) {
        log.info("Fetching payment with ID={}", paymentId);
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    /**
     * Retrieves all payment records.
     */
    @Override
    @Operation(summary = "Get all payments", description = "Retrieves a list of all payment records in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payments retrieved successfully")
    })
    public List<Payment> getAllPayments() {
        log.info("Fetching all payments");
        return paymentRepository.findAll();
    }

    /**
     * Updates payment details.
     */
    @Override
    @Operation(summary = "Update payment", description = "Updates the details of an existing payment.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment updated successfully"),
            @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public Payment updatePayment(Long paymentId, Payment updatedPayment) {
        log.info("Updating payment with ID={}", paymentId);
        Payment existingPayment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        existingPayment.setAmount(updatedPayment.getAmount());
        existingPayment.setStatus(updatedPayment.getStatus());
        existingPayment.setOrderId(updatedPayment.getOrderId());

        return paymentRepository.save(existingPayment);
    }
    /**
     * Deletes a payment by ID.
     */
    @Override
    @Operation(summary = "Delete payment", description = "Deletes a payment record by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public void deletePayment(Long paymentId) {
        log.info("Deleting payment with ID={}", paymentId);
        if (!paymentRepository.existsById(paymentId)) {
            throw new RuntimeException("Payment not found");
        }
        paymentRepository.deleteById(paymentId);
    }

    /**
     * Retrieves payment status by ID.
     */
    @Override
    @Operation(summary = "Get payment status", description = "Fetches the status of a payment by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment status retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public String getPaymentStatus(Long paymentId) {
        log.info("Fetching status for payment ID={}", paymentId);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return payment.getStatus().toString();
    }
}

