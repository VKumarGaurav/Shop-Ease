package com.ecomm.shopEase.service.impl;


import com.ecomm.shopEase.entity.Checkout;
import com.ecomm.shopEase.entity.Order;
import com.ecomm.shopEase.entity.Address;
import com.ecomm.shopEase.entity.PaymentMethod;
import com.ecomm.shopEase.repository.CheckoutRepository;
import com.ecomm.shopEase.repository.OrderRepository;
import com.ecomm.shopEase.repository.AddressRepository;
import com.ecomm.shopEase.repository.PaymentMethodRepository;
import com.ecomm.shopEase.service.services.CheckoutService;
import com.ecomm.shopEase.utility.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@Tag(name = "Checkout Service", description = "Handles the checkout process including cart confirmation, address, payment, and order placement")
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutRepository checkoutRepository;
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    public CheckoutServiceImpl(CheckoutRepository checkoutRepository,
                               OrderRepository orderRepository,
                               AddressRepository addressRepository,
                               PaymentMethodRepository paymentMethodRepository) {
        this.checkoutRepository = checkoutRepository;
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    /**
     * Initiates the checkout process for a user’s cart.
     * @param userId ID of the user
     * @return Checkout entity containing checkout details
     */
    @Override
    @Operation(summary = "Initiate checkout", description = "Starts the checkout process for the given user.")
    public Checkout initiateCheckout(Long userId) {
        Checkout checkout = new Checkout();
        checkout.setId(userId);
        checkout.setStatus("INITIATED");
        return checkoutRepository.save(checkout);
        // Create a new checkout record with INITIATED status for the given user and persist it.
    }

    /**
     * Adds a shipping address to the checkout process.
     * @param checkoutId Checkout ID
     * @param addressId Address ID chosen by the user
     * @return Updated Checkout
     */
    @Override
    @Operation(summary = "Add shipping address", description = "Attaches a chosen shipping address to the checkout.")
    public Checkout addShippingAddress(Long checkoutId, Long addressId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new RuntimeException("Checkout not found"));
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        checkout.setShippingAddress(address);
        return checkoutRepository.save(checkout);
        // Fetch checkout and address, set shippingAddress field, and save updated checkout.
    }

    /**
     * Selects a payment method during checkout.
     * @param checkoutId Checkout ID
     * @param paymentMethodId Payment Method ID
     * @return Updated Checkout
     */
    @Override
    @Operation(summary = "Select payment method", description = "Adds the chosen payment method to the checkout.")
    public Checkout selectPaymentMethod(Long checkoutId, Long paymentMethodId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new RuntimeException("Checkout not found"));
        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodId)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));

        checkout.setPaymentMethod(paymentMethod);
        return checkoutRepository.save(checkout);
        // Fetch checkout and payment method, set paymentMethod field, and save updated checkout.
    }

    /**
     * Places the order once all steps (cart, address, payment) are confirmed.
     * @param checkoutId Checkout ID
     * @return Order entity after successful placement
     */
    @Override
    @Operation(summary = "Place order", description = "Finalizes checkout and creates an order for the user.")
    public Order placeOrder(Long checkoutId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new RuntimeException("Checkout not found"));

        if (checkout.getShippingAddress() == null || checkout.getPaymentMethod() == null) {
            throw new RuntimeException("Checkout incomplete: missing address or payment method");
        }

        checkout.setStatus("COMPLETED");
        checkoutRepository.save(checkout);

        Order order = new Order();
        order.setId(checkout.getId());
        order.setShippingAddress(String.valueOf(checkout.getShippingAddress()));
        order.setPaymentMethod(checkout.getPaymentMethod());
        order.setStatus(OrderStatus.PLACED);

        return orderRepository.save(order);
        // Validate checkout completeness, mark it COMPLETED, create a new Order entity, and persist it.
    }

    /**
     * Cancels the checkout if user decides not to continue.
     * @param checkoutId Checkout ID
     */
    @Override
    @Operation(summary = "Cancel checkout", description = "Cancels the ongoing checkout process.")
    public void cancelCheckout(Long checkoutId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new RuntimeException("Checkout not found"));

        checkout.setStatus("CANCELLED");
        checkoutRepository.save(checkout);
        // Mark the checkout status as CANCELLED and save it.
    }

    /**
     * Retrieves a checkout by ID.
     * @param checkoutId Checkout ID
     * @return Checkout entity
     */
    @Override
    @Operation(summary = "Get checkout by ID", description = "Fetches checkout details for the given ID.")
    public Checkout getCheckoutById(Long checkoutId) {
        return checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new RuntimeException("Checkout not found"));
        // Return checkout if exists, otherwise throw exception.
    }

    /**
     * Retrieves all checkouts of a user.
     * @param userId ID of the user
     * @return List of Checkouts
     */
    @Override
    @Operation(summary = "Get user checkouts", description = "Fetches all checkouts initiated by a given user.")
    public List<Checkout> getCheckoutsByUser(Long userId) {
        return checkoutRepository.findByUserId(userId);
        // Query repository for all checkouts linked to the provided userId.
    }
}

