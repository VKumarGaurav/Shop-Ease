package com.ecomm.shopEase.service.services;


import com.ecomm.shopEase.entity.Cart;

public interface CartService {

    /**
     * Retrieves the cart for a user.
     * @param userId ID of the user
     * @return Cart entity
     */
    Cart getCartByUserId(Long userId);

    /**
     * Adds a product to the user's cart.
     * @param userId ID of the user
     * @param productId ID of the product
     * @param quantity Quantity of the product
     * @return Updated Cart
     */
    Cart addItemToCart(Long userId, Long productId, Integer quantity);

    /**
     * Updates the quantity of a product in the cart.
     * @param userId ID of the user
     * @param productId ID of the product
     * @param quantity New quantity
     * @return Updated Cart
     */
    Cart updateItemQuantity(Long userId, Long productId, Integer quantity);

    /**
     * Removes a product from the cart.
     * @param userId ID of the user
     * @param productId ID of the product
     * @return Updated Cart
     */
    Cart removeItemFromCart(Long userId, Long productId);

    /**
     * Clears all items from the cart.
     * @param userId ID of the user
     */
    void clearCart(Long userId);

    /**
     * Calculates the total value of items in the cart.
     * @param userId ID of the user
     * @return Total cart amount
     */
    Double calculateCartTotal(Long userId);
}

