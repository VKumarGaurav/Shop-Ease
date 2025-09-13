package com.ecomm.shopEase.service.impl;

import com.ecomm.shopEase.entity.Order;
import com.ecomm.shopEase.repository.OrderRepository;
import com.ecomm.shopEase.service.services.OrderService;
import com.ecomm.shopEase.utility.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Tag(name = "Order Service", description = "Service layer for managing customer orders")
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    /**
     * Places an order based on checkout ID.
     */
    @Override
    @Operation(summary = "Place an order", description = "Places an order from a checkout ID and returns the created order.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order placed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid checkout ID provided")
    })
    public Order placeOrder(Long checkoutId) {
        // In a real case, we'd fetch checkout details, validate, and create order
        Order order = new Order();
        order.setId(checkoutId);
        order.setStatus(OrderStatus.PLACED); // default status
        return orderRepository.save(order);
    }

    /**
     * Retrieves an order by ID.
     */
    @Override
    @Operation(summary = "Get order by ID", description = "Fetches order details by order ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public Order getOrderById(Long orderId) {
        // Fetch order from DB
        Optional<Order> order = orderRepository.findById(orderId);
        return order.orElseThrow(() -> new RuntimeException("Order not found"));
    }

    /**
     * Retrieves all orders by a specific user.
     */
    @Override
    @Operation(summary = "Get user orders", description = "Fetches all orders placed by a specific user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No orders found for user")
    })
    public List<Order> getOrdersByUserId(Long userId) {
        // Query DB for all orders of a user
        return orderRepository.findByUserId(userId);
    }

    /**
     * Retrieves all orders in the system with pagination.
     */
    @Override
    @Operation(summary = "Get all orders (paged)", description = "Retrieves all orders with pagination support.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully")
    })
    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable);
        // Returns paginated list of all orders
    }


    /**
     * Updates the status of an order.
     */
    @Override
    @Operation(summary = "Update order status", description = "Updates the status of an order.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order status updated"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public Order updateOrderStatus(Long orderId, String status) {
        // Find order and update status
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.valueOf(status));
        return orderRepository.save(order);
    }

    /**
     * Cancels an order by ID.
     *
     * @return
     */
    @Override
    @Operation(summary = "Cancel order", description = "Cancels an order based on the provided order ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order canceled successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public boolean cancelOrder(Long orderId) {
        // Mark order as canceled
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        return false;
    }
}

