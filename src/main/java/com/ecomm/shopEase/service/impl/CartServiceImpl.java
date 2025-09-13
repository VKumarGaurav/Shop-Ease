package com.ecomm.shopEase.service.impl;

import com.ecomm.shopEase.entity.Cart;
import com.ecomm.shopEase.entity.CartItem;
import com.ecomm.shopEase.entity.Checkout;
import com.ecomm.shopEase.entity.Product;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.repository.CartRepository;
import com.ecomm.shopEase.repository.CheckoutRepository;
import com.ecomm.shopEase.repository.ProductRepository;
import com.ecomm.shopEase.service.services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@Transactional
@Tag(name = "Cart Service", description = "Operations related to shopping cart management")
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CheckoutRepository checkoutRepository;

    public CartServiceImpl(CartRepository cartRepository, ProductRepository productRepository,
                           CheckoutRepository checkoutRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.checkoutRepository=checkoutRepository;
    }

    /**
     * Retrieves the cart for a user.
     * @param userId ID of the user
     * @return Cart entity
     */
    @Override
    @Operation(summary = "Retrieve user's cart", description = "Fetches the cart associated with a given user ID.")
    @Cacheable(value = "cartCache", key = "#userId")
    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setId(userId);
                    return cartRepository.save(newCart);
                });
        // If cart exists, return it; otherwise create and save a new empty cart for the user.
    }

    /**
     * Adds a product to the user's cart.
     * @param userId ID of the user
     * @param productId ID of the product
     * @param quantity Quantity of the product
     * @return Updated Cart
     */
    @Override
    @Operation(summary = "Add item to cart", description = "Adds a product with specified quantity to the user's cart.")
    public Cart addItemToCart(Long userId, Long productId, Integer quantity) {
        Cart cart = getCartByUserId(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Optional<CartItem> existingItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setCart(cart);
            cart.getCartItems().add(newItem);
        }

        return cartRepository.save(cart);
        // Check if product already exists in cart → update quantity; otherwise create and add a new CartItem.
    }

    /**
     * Updates the quantity of a product in the cart.
     * @param userId ID of the user
     * @param productId ID of the product
     * @param quantity New quantity
     * @return Updated Cart
     */
    @Override
    @Operation(summary = "Update item quantity", description = "Updates the quantity of a specific product in the cart.")
    public Cart updateItemQuantity(Long userId, Long productId, Integer quantity) {
        Cart cart = getCartByUserId(userId);

        cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));

        return cartRepository.save(cart);
        // Locate the cart item by productId, update its quantity, and save the cart.
    }

    /**
     * Removes a product from the cart.
     * @param userId ID of the user
     * @param productId ID of the product
     * @return Updated Cart
     */
    @Override
    @Operation(summary = "Remove item from cart", description = "Removes a specific product from the user's cart.")
    public Cart removeItemFromCart(Long userId, Long productId) {
        Cart cart = getCartByUserId(userId);

        cart.getCartItems().removeIf(item -> item.getProduct().getId().equals(productId));

        return cartRepository.save(cart);
        // Filter out and remove the matching cart item by productId, then save changes.
    }

    /**
     * Clears all items from the cart.
     *
     * @param userId ID of the user
     * @return
     */
    @Override
    @Operation(summary = "Clear cart", description = "Removes all items from the user's cart.")
    public boolean clearCart(Long userId) {
        Cart cart = getCartByUserId(userId);
        cart.getCartItems().clear();
        cartRepository.save(cart);
        // Empty the cart by clearing items list and persist the updated cart.
        return false;
    }

    /**
     * Calculates the total value of items in the cart.
     * @param userId ID of the user
     * @return Total cart amount
     */
    @Override
    @Operation(summary = "Calculate cart total", description = "Calculates the total price of all items in the user's cart.")
    public Double calculateCartTotal(Long userId) {
        Cart cart = getCartByUserId(userId);

        return cart.getCartItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
        // Multiply each product's price by its quantity and sum all values to get total cart cost.
    }

    @Override
    public Page<Cart> getAllCartsPaged(Pageable pageable) {
        log.info("Fetching all carts with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Cart> carts = cartRepository.findAll(pageable); // Fetch paginated carts from DB
        if (carts.isEmpty()) {
            log.warn("No carts found in the system");
            throw new ResourceNotFoundException("No carts found in the system", "");
        }

        return carts; // Returns paginated list of carts
        // TODO: Consider caching if this method is called frequently
    }

    @Override
    public Page<Checkout> getCheckoutsByUserPaged(Long userId, Pageable pageable) {
        log.info("Fetching checkouts for userId={} with pagination: page={}, size={}", userId, pageable.getPageNumber(), pageable.getPageSize());

        Page<Checkout> checkouts = checkoutRepository.findByUserId(userId, pageable); // DB call
        if (checkouts.isEmpty()) {
            log.warn("No checkouts found for userId={}", userId);
            throw new ResourceNotFoundException("No checkouts found for userId=" + userId, "");
        }

        return checkouts; // Returns paginated list of checkouts for the user
        // TODO: Consider caching for repeated queries by user
    }
}

