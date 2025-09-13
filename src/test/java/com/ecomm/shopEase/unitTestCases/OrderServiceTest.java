package com.ecomm.shopEase.unitTestCases;


import com.ecomm.shopEase.entity.Order;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.repository.OrderRepository;
import com.ecomm.shopEase.service.impl.OrderServiceImpl;
import com.ecomm.shopEase.utility.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link OrderServiceImpl}.
 */
@Tag(name = "Order Service Test", description = "Unit tests for Order service with pagination, exceptions, and role-based security")
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleOrder = new Order();
        sampleOrder.setId(1L);
        sampleOrder.setStatus(OrderStatus.PLACED);
    }

    /**
     * Place order test.
     */
    @Test
    @Operation(summary = "Place order", description = "Verifies placing an order sets status to PLACED")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order placed successfully")
    })
    void testPlaceOrder_Success() {
        when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

        Order order = orderService.placeOrder(1L);

        assertNotNull(order);
        assertEquals(OrderStatus.PLACED, order.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    /**
     * Get order by ID test (found).
     */
    @Test
    @Operation(summary = "Get order by ID", description = "Should return order when ID exists")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    void testGetOrderById_Found() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

        Order order = orderService.getOrderById(1L);

        assertNotNull(order);
        assertEquals(1L, order.getId());
    }

    /**
     * Get order by ID test (not found).
     */
    @Test
    @Operation(summary = "Get order by ID (not found)", description = "Should throw ResourceNotFoundException")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    void testGetOrderById_NotFound() {
        when(orderRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(2L));
    }

    /**
     * Get user orders test (found).
     */
    @Test
    @Operation(summary = "Get user orders", description = "Should return all orders of a user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No orders found")
    })
    void testGetOrdersByUserId_Found() {
        when(orderRepository.findByUserId(1L)).thenReturn(List.of(sampleOrder));

        List<Order> orders = orderService.getOrdersByUserId(1L);

        assertFalse(orders.isEmpty());
        assertEquals(1, orders.size());
    }

    /**
     * Get user orders test (not found).
     */
    @Test
    @Operation(summary = "Get user orders (not found)", description = "Should throw exception if user has no orders")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "No orders found for user")
    })
    void testGetOrdersByUserId_NotFound() {
        when(orderRepository.findByUserId(2L)).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrdersByUserId(2L));
    }

    /**
     * Get all orders with pagination test.
     */
    /**
     * Get all orders with pagination test.
     */
    @Test
    @Operation(summary = "Get all orders paged", description = "Should return paginated orders")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully")
    })
    void testGetAllOrdersPaged() {
        PageRequest pageable = PageRequest.of(0, 5);
        Page<Order> page = new PageImpl<>(List.of(sampleOrder));

        when(orderRepository.findAll(pageable)).thenReturn(page);

        Page<Order> result = (Page<Order>) orderService.getAllOrders(pageable);

        assertEquals(1, result.getContent().size());
    }


    /**
     * Update order status test.
     */
    @Test
    @Operation(summary = "Update order status", description = "Should update status if order exists")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order status updated"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    void testUpdateOrderStatus_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(sampleOrder)).thenReturn(sampleOrder);

        Order updated = orderService.updateOrderStatus(1L, "CANCELLED");

        assertEquals(OrderStatus.CANCELLED, updated.getStatus());
    }

    /**
     * Cancel order test.
     */
    @Test
    @Operation(summary = "Cancel order", description = "Should cancel order if found")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    void testCancelOrder_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(sampleOrder)).thenReturn(sampleOrder);

        boolean result = orderService.cancelOrder(1L);

        assertTrue(result);
        assertEquals(OrderStatus.CANCELLED, sampleOrder.getStatus());
    }
}

