package com.ecomm.shopEase.service.impl;

import com.ecomm.shopEase.entity.*;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.repository.*;
import com.ecomm.shopEase.service.services.CheckoutService;
import com.ecomm.shopEase.utility.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;

import java.util.List;

@Slf4j
@Service
@Transactional
@Tag(name = "Checkout Service", description = "Handles checkout process: cart confirmation, address, payment, and order placement")
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutRepository checkoutRepository;
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final HttpServletRequest request;
    private final CartRepository cartRepository;

    public CheckoutServiceImpl(CheckoutRepository checkoutRepository,
                               OrderRepository orderRepository,
                               AddressRepository addressRepository,
                               PaymentMethodRepository paymentMethodRepository,
                               CartRepository cartRepository,
                               HttpServletRequest request) {
        this.checkoutRepository = checkoutRepository;
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.cartRepository=cartRepository;
        this.request= request;
    }

    /**
     * Initiates the checkout process for a user’s cart.
     */
    @Override
    @Operation(summary = "Initiate checkout", description = "Starts the checkout process for the given user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkout initiated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid userId provided")
    })
    public Checkout initiateCheckout(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BadRequestException("Invalid userId provided");
        }
        Checkout checkout = new Checkout();
        checkout.setId(userId);
        checkout.setStatus("INITIATED");
        return checkoutRepository.save(checkout);
        // Creates new checkout record with INITIATED status for given user.
    }

    /**
     * Adds a shipping address to the checkout process.
     */
    @Override
    @Operation(summary = "Add shipping address", description = "Attaches a chosen shipping address to the checkout.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Address added successfully"),
            @ApiResponse(responseCode = "404", description = "Checkout or Address not found")
    })
    public Checkout addShippingAddress(Long checkoutId, Long addressId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Checkout not found with id: " + checkoutId,request.getRequestURI()));
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId,request.getRequestURI()));

        checkout.setShippingAddress(address);
        return checkoutRepository.save(checkout);
        // Updates checkout entity with selected shipping address.
    }

    /**
     * Selects a payment method during checkout.
     */
    @Override
    @Operation(summary = "Select payment method", description = "Adds the chosen payment method to the checkout.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment method added successfully"),
            @ApiResponse(responseCode = "404", description = "Checkout or Payment method not found")
    })
    public Checkout selectPaymentMethod(Long checkoutId, Long paymentMethodId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Checkout not found with id: " + checkoutId,request.getRequestURI()));
        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method not found with id: " + paymentMethodId,request.getRequestURI()));

        checkout.setPaymentMethod(paymentMethod);
        return checkoutRepository.save(checkout);
        // Sets selected payment method in checkout entity and persists it.
    }

    /**
     * Places the order once all steps (cart, address, payment) are confirmed.
     */
    @Override
    @Operation(summary = "Place order", description = "Finalizes checkout and creates an order for the user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order placed successfully"),
            @ApiResponse(responseCode = "400", description = "Checkout incomplete or missing details"),
            @ApiResponse(responseCode = "404", description = "Checkout not found")
    })
    public Order placeOrder(Long checkoutId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Checkout not found with id: " + checkoutId,request.getRequestURI()));

        if (checkout.getShippingAddress() == null || checkout.getPaymentMethod() == null) {
            throw new BadRequestException("Checkout incomplete: missing address or payment method");
        }

        checkout.setStatus("COMPLETED");
        checkoutRepository.save(checkout);

        Order order = new Order();
        order.setId(checkout.getId());
        order.setShippingAddress(checkout.getShippingAddress().toString());
        order.setPaymentMethod(checkout.getPaymentMethod());
        order.setStatus(OrderStatus.PLACED);

        return orderRepository.save(order);
        // Marks checkout COMPLETED and creates order with status PLACED.
    }

    /**
     * Cancels the checkout if user decides not to continue.
     */
    @Override
    @Operation(summary = "Cancel checkout", description = "Cancels the ongoing checkout process.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkout cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Checkout not found")
    })
    public boolean cancelCheckout(Long checkoutId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Checkout not found with id: " + checkoutId,request.getRequestURI()));

        checkout.setStatus("CANCELLED");
        checkoutRepository.save(checkout);
        return true;
        // Updates checkout status to CANCELLED and persists it.
    }

    /**
     * Retrieves a checkout by ID.
     */
    @Override
    @Operation(summary = "Get checkout by ID", description = "Fetches checkout details for the given ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkout retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Checkout not found")
    })
    public Checkout getCheckoutById(Long checkoutId) {
        return checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Checkout not found with id: " + checkoutId,request.getRequestURI()));
        // Returns checkout if exists, else throws ResourceNotFoundException.
    }

    /**
     * Retrieves all checkouts of a user.
     */
    @Override
    @Operation(summary = "Get user checkouts", description = "Fetches all checkouts initiated by a given user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkouts retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No checkouts found for user")
    })
    public List<Checkout> getCheckoutsByUser(Long userId) {
        List<Checkout> checkouts = checkoutRepository.findByUserId(userId);
        if (checkouts.isEmpty()) {
            throw new ResourceNotFoundException("No checkouts found for user with id: " + userId,request.getRequestURI());
        }
        return checkouts;
        // Returns list of user checkouts or throws if none found.
    }

    /**
     * Retrieves paginated checkouts of a user.
     */
    @Override
    @Operation(summary = "Get user checkouts (paged)", description = "Fetches paginated checkouts for a given user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkouts retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No checkouts found for user")
    })
    public Page<Checkout> getCheckoutsByUserPaged(Long userId, Pageable pageable) {
        Page<Checkout> page = checkoutRepository.findByUserId(userId, pageable);
        if (page.isEmpty()) {
            throw new ResourceNotFoundException("No checkouts found for user with id: " + userId,request.getRequestURI());
        }
        return page;
        // Returns paged checkouts for user, or throws exception if none exist.
    }

    /**
     * Returns paginated carts with exception handling.
     */
    @Override
    public Page<Cart> getAllCartsPaged(Pageable pageable) {
        log.info("Fetching all carts with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Cart> carts = cartRepository.findAll(pageable);
        if (carts.isEmpty()) {
            log.error("No carts found in the system.");
            throw new ResourceNotFoundException("No carts found in the system.", "");
        }
        return carts;
    }
}
