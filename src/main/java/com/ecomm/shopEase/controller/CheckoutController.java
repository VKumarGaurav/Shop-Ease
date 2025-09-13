package com.ecomm.shopEase.controller;

import com.ecomm.shopEase.entity.Checkout;
import com.ecomm.shopEase.entity.Order;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.service.services.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for managing the checkout process and orders.
 */
@RestController
@RequestMapping("/api/checkout")
@Tag(name = "Checkout Controller", description = "Endpoints for managing checkout and order placement")
@Slf4j
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final HttpServletRequest request;

    public CheckoutController(CheckoutService checkoutService, HttpServletRequest request) {
        this.checkoutService = checkoutService;
        this.request = request;
    }

    @PostMapping("/initiate/{userId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Initiate checkout", description = "Starts the checkout process for a specific user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkout initiated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Checkout> initiateCheckout(@PathVariable Long userId) {
        log.info("Initiating checkout for userId={}", userId);
        Checkout checkout = checkoutService.initiateCheckout(userId);
        if (checkout == null) {
            log.error("User not found for checkout initiation, userId={}", userId);
            throw new ResourceNotFoundException("User not found with ID: " + userId, request.getRequestURI());
        }
        log.debug("Checkout initiated: {}", checkout);
        return ResponseEntity.ok(checkout);
    }

    @PutMapping("/{checkoutId}/address/{addressId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Add shipping address", description = "Attaches a selected shipping address to the checkout.")
    public ResponseEntity<Checkout> addShippingAddress(@PathVariable Long checkoutId,
                                                       @PathVariable Long addressId) {
        log.info("Adding shipping addressId={} to checkoutId={}", addressId, checkoutId);
        Checkout checkout = checkoutService.addShippingAddress(checkoutId, addressId);
        if (checkout == null) {
            log.error("Checkout or address not found (checkoutId={}, addressId={})", checkoutId, addressId);
            throw new ResourceNotFoundException("Checkout or Address not found (checkoutId=" + checkoutId + ", addressId=" + addressId + ")", request.getRequestURI());
        }
        log.debug("Shipping address added to checkout: {}", checkout);
        return ResponseEntity.ok(checkout);
    }

    @PutMapping("/{checkoutId}/payment/{paymentMethodId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Select payment method", description = "Adds a selected payment method to the checkout.")
    public ResponseEntity<Checkout> selectPaymentMethod(@PathVariable Long checkoutId,
                                                        @PathVariable Long paymentMethodId) {
        log.info("Selecting payment methodId={} for checkoutId={}", paymentMethodId, checkoutId);
        Checkout checkout = checkoutService.selectPaymentMethod(checkoutId, paymentMethodId);
        if (checkout == null) {
            log.error("Checkout or payment method not found (checkoutId={}, paymentMethodId={})", checkoutId, paymentMethodId);
            throw new ResourceNotFoundException("Checkout or Payment method not found (checkoutId=" + checkoutId + ", paymentMethodId=" + paymentMethodId + ")", request.getRequestURI());
        }
        log.debug("Payment method selected for checkout: {}", checkout);
        return ResponseEntity.ok(checkout);
    }

    @PostMapping("/{checkoutId}/place-order")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Place order", description = "Finalizes checkout and creates an order.")
    public ResponseEntity<Order> placeOrder(@PathVariable Long checkoutId) {
        log.info("Placing order for checkoutId={}", checkoutId);
        Order order = checkoutService.placeOrder(checkoutId);
        if (order == null) {
            log.error("Checkout incomplete or invalid for checkoutId={}", checkoutId);
            throw new BadRequestException("Checkout is incomplete or invalid for checkoutId=" + checkoutId);
        }
        log.debug("Order placed: {}", order);
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{checkoutId}/cancel")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Cancel checkout", description = "Cancels an active checkout process.")
    public ResponseEntity<Void> cancelCheckout(@PathVariable Long checkoutId) {
        log.info("Canceling checkoutId={}", checkoutId);
        boolean canceled = checkoutService.cancelCheckout(checkoutId);
        if (!canceled) {
            log.error("Checkout not found for cancellation, checkoutId={}", checkoutId);
            throw new ResourceNotFoundException("Checkout not found for checkoutId=" + checkoutId, request.getRequestURI());
        }
        log.debug("Checkout canceled: checkoutId={}", checkoutId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{checkoutId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Get checkout by ID", description = "Fetches details of a specific checkout.")
    public ResponseEntity<Checkout> getCheckoutById(@PathVariable Long checkoutId) {
        log.info("Fetching checkout by checkoutId={}", checkoutId);
        Checkout checkout = checkoutService.getCheckoutById(checkoutId);
        if (checkout == null) {
            log.error("Checkout not found checkoutId={}", checkoutId);
            throw new ResourceNotFoundException("Checkout not found with ID: " + checkoutId, request.getRequestURI());
        }
        log.debug("Checkout retrieved: {}", checkout);
        return ResponseEntity.ok(checkout);
    }

    @GetMapping("/user/{userId}/paged")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Get user checkouts with pagination", description = "Fetches paginated list of checkouts initiated by a user.")
    public ResponseEntity<Page<Checkout>> getCheckoutsByUserPaged(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        log.info("Fetching paginated checkouts for userId={}, page={}, size={}, sortBy={}, sortDir={}", userId, page, size, sortBy, sortDir);

        if (page < 0 || size <= 0) {
            log.error("Invalid pagination parameters: page={}, size={}", page, size);
            throw new BadRequestException("Page index must be >= 0 and size must be > 0");
        }

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Checkout> checkouts = checkoutService.getCheckoutsByUserPaged(userId, pageable);
        if (checkouts.isEmpty()) {
            log.error("No checkouts found for userId={}", userId);
            throw new ResourceNotFoundException("No checkouts found for userId=" + userId, request.getRequestURI());
        }

        log.debug("Paginated checkouts retrieved: {}", checkouts);
        return ResponseEntity.ok(checkouts);
    }
}
