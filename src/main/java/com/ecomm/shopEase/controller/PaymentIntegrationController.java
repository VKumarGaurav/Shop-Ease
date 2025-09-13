package com.ecomm.shopEase.controller;

import com.ecomm.shopEase.entity.Payment;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.service.services.PaymentIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * REST Controller for managing external payment integrations.
 * Secured using JWT + Role-based authorization.
 * Provides APIs to initiate, verify, refund, cancel payments,
 * and fetch paginated payment records.
 */
@RestController
@RequestMapping("/api/payment-integration")
@RequiredArgsConstructor
@Tag(name = "Payment Integration Controller", description = "APIs for handling external payment gateway operations")
@Slf4j
public class PaymentIntegrationController {

    private final PaymentIntegrationService paymentIntegrationService;
    private final HttpServletRequest request;

    @PostMapping("/initiate")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Initiate Payment", description = "Initiates a payment request for an order with a given amount.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment initiated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order details provided"),
            @ApiResponse(responseCode = "502", description = "Error communicating with payment gateway")
    })
    public ResponseEntity<String> initiatePayment(@RequestParam Long orderId, @RequestParam Double amount) {
        log.info("Initiating payment for orderId={}, amount={}", orderId, amount);

        if (orderId == null || orderId <= 0) {
            log.error("Invalid order ID: {}", orderId);
            throw new BadRequestException("Invalid order ID: " + orderId);
        }
        if (amount == null || amount <= 0) {
            log.error("Invalid amount: {}", amount);
            throw new BadRequestException("Amount must be greater than zero");
        }

        String transactionRef = paymentIntegrationService.initiatePayment(orderId, amount);
        if (transactionRef == null) {
            log.error("Failed to initiate payment for orderId={}", orderId);
            throw new ResourceNotFoundException("Failed to initiate payment for orderId=" + orderId, request.getRequestURI());
        }

        log.debug("Payment initiated successfully, transactionRef={}", transactionRef);
        return ResponseEntity.ok(transactionRef);
    }

    @GetMapping("/verify/{transactionId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Verify Payment", description = "Checks the payment status from the external payment gateway.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment status retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "502", description = "Payment gateway error")
    })
    public ResponseEntity<String> verifyPayment(@PathVariable String transactionId) {
        log.info("Verifying payment transactionId={}", transactionId);

        String status = paymentIntegrationService.verifyPayment(transactionId);
        if (status == null) {
            log.error("Transaction not found: {}", transactionId);
            throw new ResourceNotFoundException("Transaction not found: " + transactionId, request.getRequestURI());
        }

        log.debug("Payment status retrieved: transactionId={}, status={}", transactionId, status);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/refund")
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Refund Payment", description = "Refunds an existing payment through the external gateway.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Refund processed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid refund request"),
            @ApiResponse(responseCode = "502", description = "Payment gateway error")
    })
    public ResponseEntity<Boolean> refundPayment(@RequestBody Payment payment) {
        log.info("Processing refund for payment: {}", payment);

        if (payment == null || payment.getOrderId() == null || payment.getAmount() == null) {
            log.error("Incomplete payment details: {}", payment);
            throw new BadRequestException("Payment details are incomplete");
        }

        boolean refunded = paymentIntegrationService.refundPayment(payment);
        if (!refunded) {
            log.error("Failed to refund payment for orderId={}", payment.getOrderId());
            throw new ResourceNotFoundException("Failed to refund payment for orderId=" + payment.getOrderId(), request.getRequestURI());
        }

        log.debug("Payment refunded successfully for orderId={}", payment.getOrderId());
        return ResponseEntity.ok(true);
    }

    @DeleteMapping("/cancel/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Cancel Payment", description = "Cancels a payment transaction (if supported by the gateway).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment canceled successfully"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "502", description = "Payment gateway error")
    })
    public ResponseEntity<Boolean> cancelPayment(@PathVariable String transactionId) {
        log.info("Canceling payment transactionId={}", transactionId);

        boolean canceled = paymentIntegrationService.cancelPayment(transactionId);
        if (!canceled) {
            log.error("Failed to cancel payment or transaction not found: {}", transactionId);
            throw new ResourceNotFoundException("Transaction not found or cannot be canceled: " + transactionId, request.getRequestURI());
        }

        log.debug("Payment canceled successfully: transactionId={}", transactionId);
        return ResponseEntity.ok(true);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Get All Payments (Paginated)", description = "Retrieves a paginated list of all payments.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payments retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid page parameters")
    })
    public ResponseEntity<Page<Payment>> getAllPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Fetching all payments: page={}, size={}", page, size);

        if (page < 0 || size <= 0) {
            log.error("Invalid pagination parameters: page={}, size={}", page, size);
            throw new BadRequestException("Page index must be >= 0 and size must be > 0");
        }

        // Mock payments list for demonstration
        List<Payment> payments = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            Payment p = new Payment();
            p.setOrderId((long) i);
            p.setAmount(100.0 + i);
            payments.add(p);
        }

        int start = Math.min(page * size, payments.size());
        int end = Math.min(start + size, payments.size());
        List<Payment> pagedList = payments.subList(start, end);

        log.debug("Returning paginated payments: totalPayments={}, returnedPayments={}", payments.size(), pagedList.size());
        return ResponseEntity.ok(new PageImpl<>(pagedList, PageRequest.of(page, size), payments.size()));
    }
}
