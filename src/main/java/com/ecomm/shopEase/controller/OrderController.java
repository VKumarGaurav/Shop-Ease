package com.ecomm.shopEase.controller;

import com.ecomm.shopEase.entity.Order;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.service.services.OrderService;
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

import java.util.List;

/**
 * REST Controller for managing customer orders.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order Controller", description = "APIs for managing orders")
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final HttpServletRequest request;

    @PostMapping("/place/{checkoutId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Place an order", description = "Creates a new order from checkout ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order placed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid checkout ID")
    })
    public ResponseEntity<Order> placeOrder(@PathVariable Long checkoutId) {
        log.info("Placing order for checkoutId={}", checkoutId);
        Order order = orderService.placeOrder(checkoutId);
        if (order == null) {
            log.error("Invalid checkout ID, cannot place order: checkoutId={}", checkoutId);
            throw new BadRequestException("Invalid checkout ID: " + checkoutId);
        }
        log.debug("Order placed successfully: {}", order);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Get order by ID", description = "Fetches details of an order by order ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<Order> getOrderById(@PathVariable Long orderId) {
        log.info("Fetching order by orderId={}", orderId);
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            log.error("Order not found: orderId={}", orderId);
            throw new ResourceNotFoundException("Order not found with ID: " + orderId, request.getRequestURI());
        }
        log.debug("Order retrieved: {}", order);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Get user orders", description = "Fetches all orders placed by a given user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No orders found for user")
    })
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        log.info("Fetching orders for userId={}", userId);
        List<Order> orders = orderService.getOrdersByUserId(userId);
        if (orders.isEmpty()) {
            log.error("No orders found for userId={}", userId);
            throw new ResourceNotFoundException("No orders found for user ID: " + userId, request.getRequestURI());
        }
        log.debug("Orders retrieved: {}", orders);
        return ResponseEntity.ok(orders);
    }

    @GetMapping
    @PreAuthorize("hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Get all orders (paginated)", description = "Retrieves all orders in the system with pagination support.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters")
    })
    public ResponseEntity<Page<Order>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Fetching all orders with pagination: page={}, size={}", page, size);

        if (page < 0 || size <= 0) {
            log.error("Invalid pagination parameters: page={}, size={}", page, size);
            throw new BadRequestException("Page index must be >= 0 and size must be > 0");
        }

        List<Order> allOrders = orderService.getAllOrders(PageRequest.ofSize(page));
        int start = Math.min(page * size, allOrders.size());
        int end = Math.min(start + size, allOrders.size());

        Page<Order> pagedOrders = new PageImpl<>(allOrders.subList(start, end), PageRequest.of(page, size), allOrders.size());
        log.debug("Paginated orders retrieved: totalOrders={}, returnedOrders={}", allOrders.size(), pagedOrders.getContent().size());
        return ResponseEntity.ok(pagedOrders);
    }

    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Update order status", description = "Updates the status of an existing order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order status updated"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long orderId, @RequestParam String status) {
        log.info("Updating order status for orderId={} to '{}'", orderId, status);
        Order order = orderService.updateOrderStatus(orderId, status);
        if (order == null) {
            log.error("Order not found: orderId={}", orderId);
            throw new ResourceNotFoundException("Order not found with ID: " + orderId, request.getRequestURI());
        }
        log.debug("Order status updated: {}", order);
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Cancel order", description = "Cancels an existing order by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order canceled successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId) {
        log.info("Canceling order with orderId={}", orderId);
        boolean canceled = orderService.cancelOrder(orderId);
        if (!canceled) {
            log.error("Order not found: orderId={}", orderId);
            throw new ResourceNotFoundException("Order not found with ID: " + orderId, request.getRequestURI());
        }
        log.debug("Order canceled: orderId={}", orderId);
        return ResponseEntity.ok().build();
    }
}
