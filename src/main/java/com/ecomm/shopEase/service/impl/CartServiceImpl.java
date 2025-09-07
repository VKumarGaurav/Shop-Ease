package com.ecomm.shopEase.service.impl;

import com.ecomm.shopEase.entity.Cart;
import com.ecomm.shopEase.entity.CartItem;
import com.ecomm.shopEase.entity.Product;
import com.ecomm.shopEase.repository.CartRepository;
import com.ecomm.shopEase.repository.ProductRepository;
import com.ecomm.shopEase.service.services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
@Tag(name = "Cart Service", description = "Operations related to shopping cart management")
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartServiceImpl(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    /**
     * Retrieves the cart for a user.
     * @param userId ID of the user
     * @return Cart entity
     */
    @Override
    @Operation(summary = "Retrieve user's cart", description = "Fetches the cart associated with a given user ID.")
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
     * @param userId ID of the user
     */
    @Override
    @Operation(summary = "Clear cart", description = "Removes all items from the user's cart.")
    public void clearCart(Long userId) {
        Cart cart = getCartByUserId(userId);
        cart.getCartItems().clear();
        cartRepository.save(cart);
        // Empty the cart by clearing items list and persist the updated cart.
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
}

