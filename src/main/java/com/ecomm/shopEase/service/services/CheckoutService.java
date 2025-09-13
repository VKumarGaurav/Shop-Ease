package com.ecomm.shopEase.service.services;


import com.ecomm.shopEase.entity.Cart;
import com.ecomm.shopEase.entity.Checkout;
import com.ecomm.shopEase.entity.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.util.List;

public interface CheckoutService {

    /**
     * Initiates the checkout process for a user’s cart.
     * @param userId ID of the user
     * @return Checkout entity containing checkout details
     */
    Checkout initiateCheckout(Long userId);

    /**
     * Adds a shipping address to the checkout process.
     * @param checkoutId Checkout ID
     * @param addressId Address ID chosen by the user
     * @return Updated Checkout
     */
    Checkout addShippingAddress(Long checkoutId, Long addressId);

    /**
     * Selects a payment method during checkout.
     * @param checkoutId Checkout ID
     * @param paymentMethodId Payment Method ID
     * @return Updated Checkout
     */
    Checkout selectPaymentMethod(Long checkoutId, Long paymentMethodId);

    /**
     * Places the order once all steps (cart, address, payment) are confirmed.
     * @param checkoutId Checkout ID
     * @return Order entity after successful placement
     */
    Order placeOrder(Long checkoutId);

    /**
     * Cancels the checkout if user decides not to continue.
     *
     * @param checkoutId Checkout ID
     * @return
     */
    boolean cancelCheckout(Long checkoutId);

    /**
     * Retrieves a checkout by ID.
     * @param checkoutId Checkout ID
     * @return Checkout entity
     */
    Checkout getCheckoutById(Long checkoutId);

    /**
     * Retrieves all checkouts of a user.
     * @param userId ID of the user
     * @return List of Checkouts
     */
    List<Checkout> getCheckoutsByUser(Long userId);

    /**
     * Retrieves paginated checkouts for a specific user.
     *
     * @param userId ID of the user
     * @param pageable Pagination information
     * @return Page of Checkout objects
     */
    Page<Checkout> getCheckoutsByUserPaged(Long userId, Pageable pageable);

    /**
     * Retrieves all carts in a paginated format.
     *
     * @param pageable Pagination information
     * @return Page of Cart objects
     */
    Page<Cart> getAllCartsPaged(Pageable pageable);
}

