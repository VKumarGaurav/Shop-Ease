package com.ecomm.shopEase.service.services;

import com.ecomm.shopEase.entity.Order;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface OrderService {

    /**
     * Places an order from a checkout.
     * @param checkoutId ID of the checkout
     * @return Placed Order
     */
    Order placeOrder(Long checkoutId);

    /**
     * Retrieves an order by ID.
     * @param orderId ID of the order
     * @return Order entity
     */
    Order getOrderById(Long orderId);

    /**
     * Retrieves all orders placed by a user.
     * @param userId ID of the user
     * @return List of orders
     */
    List<Order> getOrdersByUserId(Long userId);

    /**
     * Retrieves all orders in the system.
     * @return List of orders
     */
    List<Order> getAllOrders(PageRequest pageable);

    /**
     * Updates the status of an order.
     * @param orderId ID of the order
     * @param status New status (PLACED, SHIPPED, COMPLETED, etc.)
     * @return Updated Order
     */
    Order updateOrderStatus(Long orderId, String status);

    /**
     * Cancels an order by ID.
     *
     * @param orderId ID of the order
     * @return
     */
    boolean cancelOrder(Long orderId);
}

