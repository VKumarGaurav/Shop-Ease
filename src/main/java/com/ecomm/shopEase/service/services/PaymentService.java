package com.ecomm.shopEase.service.services;

import com.ecomm.shopEase.entity.Payment;

import java.util.List;import com.ecomm.shopEase.entity.Payment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for managing payment operations
 * Provides CRUD operations and payment status retrieval functionality
 *
 * @Tag PaymentService
 * @Description Handles all payment-related business logic and operations
 */
@Tag(name = "Payment Service", description = "Service layer for managing payment operations including creation, retrieval, updating, and deletion of payments")
public interface PaymentService {

    /**
     * Creates a new payment record in the system
     *
     * @param payment the payment entity to be created
     * @return the created payment with generated ID
     */
    @Operation(summary = "Create a new payment", description = "Creates a new payment record with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid payment data provided"),
            @ApiResponse(responseCode = "500", description = "Internal server error during payment creation")
    })
    Payment createPayment(Payment payment);

    /**
     * Retrieves a payment by its unique identifier
     *
     * @param paymentId the ID of the payment to retrieve
     * @return the payment entity if found
     * @throws RuntimeException if payment with the given ID is not found
     */
    @Operation(summary = "Get payment by ID", description = "Retrieves a specific payment using its unique identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Payment with the specified ID not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error during payment retrieval")
    })
    Payment getPaymentById(Long paymentId);

    /**
     * Retrieves all payment records from the system
     *
     * @return a list of all payments
     */
    @Operation(summary = "Get all payments", description = "Retrieves a complete list of all payment records in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payments retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error during payments retrieval")
    })
    List<Payment> getAllPayments();

    /**
     * Retrieves payment records with pagination support
     *
     * @param pageable pagination information (page number, size, sorting)
     * @return a page of payment records
     */
    @Operation(summary = "Get paginated payments", description = "Retrieves payments with pagination support for efficient data handling")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paginated payments retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error during paginated payments retrieval")
    })
    Page<Payment> getAllPayments(Pageable pageable);

    /**
     * Updates an existing payment record
     *
     * @param paymentId the ID of the payment to update
     * @param updatedPayment the payment entity with updated values
     * @return the updated payment entity
     * @throws RuntimeException if payment with the given ID is not found
     */
    @Operation(summary = "Update payment", description = "Updates an existing payment record with new values")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment updated successfully"),
            @ApiResponse(responseCode = "404", description = "Payment with the specified ID not found"),
            @ApiResponse(responseCode = "400", description = "Invalid payment data provided for update"),
            @ApiResponse(responseCode = "500", description = "Internal server error during payment update")
    })
    Payment updatePayment(Long paymentId, Payment updatedPayment);

    /**
     * Deletes a payment record from the system
     *
     * @param paymentId the ID of the payment to delete
     * @throws RuntimeException if payment with the given ID is not found
     */
    @Operation(summary = "Delete payment", description = "Permanently removes a payment record from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Payment with the specified ID not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error during payment deletion")
    })
    void deletePayment(Long paymentId);

    /**
     * Retrieves the status of a specific payment
     *
     * @param paymentId the ID of the payment to check
     * @return the status of the payment as a string
     * @throws RuntimeException if payment with the given ID is not found
     */
    @Operation(summary = "Get payment status", description = "Retrieves the current status of a specific payment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment status retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Payment with the specified ID not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error during status retrieval")
    })
    String getPaymentStatus(Long paymentId);
}
