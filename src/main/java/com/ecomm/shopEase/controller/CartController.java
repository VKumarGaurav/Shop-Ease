package com.ecomm.shopEase.controller;

import com.ecomm.shopEase.entity.Cart;
import com.ecomm.shopEase.entity.Checkout;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.service.services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for managing shopping carts.
 */
@RestController
@RequestMapping("/api/cart")
@Tag(name = "Cart Controller", description = "Endpoints for managing shopping carts")
@AllArgsConstructor
@Slf4j
public class CartController {

    private final CartService cartService;
    private final HttpServletRequest request;

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Get cart by user ID", description = "Fetches the shopping cart of a given user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    public ResponseEntity<Cart> getCartByUser(@PathVariable Long userId) {
        log.info("Fetching cart for userId={}", userId);
        Cart cart = cartService.getCartByUserId(userId);
        if (cart == null) {
            log.error("Cart not found for userId={}", userId);
            throw new ResourceNotFoundException("Cart not found for user ID: " + userId, request.getRequestURI());
        }
        log.debug("Cart retrieved: {}", cart);
        return ResponseEntity.ok(cart);
    }

    @GetMapping("/paged")
    @PreAuthorize("hasRole('MASTER') or hasRole('ADMIN')")
    @Operation(summary = "Get all carts (paged)", description = "Fetches all carts in a paginated manner.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paged carts retrieved successfully")
    })
    public ResponseEntity<Page<Cart>> getAllCartsPaged(Pageable pageable) {
        log.info("Fetching all carts with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Cart> carts = cartService.getAllCartsPaged(pageable);
        log.debug("Paged carts retrieved: {}", carts);
        return ResponseEntity.ok(carts);
    }

    @PostMapping("/{userId}/add/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Add product to cart", description = "Adds a product with the given quantity to the user's cart.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product added to cart successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity"),
            @ApiResponse(responseCode = "404", description = "User or Product not found")
    })
    public ResponseEntity<Cart> addItemToCart(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer quantity) {

        log.info("Adding productId={} with quantity={} to cart for userId={}", productId, quantity, userId);
        if (quantity <= 0) {
            log.error("Invalid quantity {} for productId={} and userId={}", quantity, productId, userId);
            throw new BadRequestException("Quantity must be greater than zero");
        }

        Cart cart = cartService.addItemToCart(userId, productId, quantity);
        if (cart == null) {
            log.error("User or Product not found for userId={}, productId={}", userId, productId);
            throw new ResourceNotFoundException("User or Product not found for userId=" + userId + ", productId=" + productId, request.getRequestURI());
        }

        log.debug("Product added to cart: {}", cart);
        return ResponseEntity.ok(cart);
    }

    @PutMapping("/{userId}/update/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Update product quantity", description = "Updates the quantity of a specific product in the user's cart.")
    public ResponseEntity<Cart> updateItemQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        log.info("Updating quantity of productId={} to {} for userId={}", productId, quantity, userId);
        if (quantity == null || quantity <= 0) {
            log.error("Invalid quantity {} for update", quantity);
            throw new BadRequestException("Quantity must be a positive integer");
        }

        Cart cart = cartService.updateItemQuantity(userId, productId, quantity);
        if (cart == null) {
            log.error("ProductId={} not found in cart for userId={}", productId, userId);
            throw new ResourceNotFoundException("Product with ID=" + productId + " not found in user's cart", request.getRequestURI());
        }

        log.debug("Cart after update: {}", cart);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/{userId}/remove/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Remove product from cart", description = "Removes a product from the user's cart.")
    public ResponseEntity<Cart> removeItemFromCart(
            @PathVariable Long userId,
            @PathVariable Long productId) {

        log.info("Removing productId={} from cart for userId={}", productId, userId);
        Cart cart = cartService.removeItemFromCart(userId, productId);
        if (cart == null) {
            log.error("ProductId={} not found in cart for userId={}", productId, userId);
            throw new ResourceNotFoundException("Product with ID=" + productId + " not found in cart for userId=" + userId, request.getRequestURI());
        }

        log.debug("Cart after removal: {}", cart);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/{userId}/clear")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Clear cart", description = "Removes all items from the user's cart.")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        log.info("Clearing cart for userId={}", userId);
        boolean cleared = cartService.clearCart(userId);
        if (!cleared) {
            log.error("Cart not found for userId={}", userId);
            throw new ResourceNotFoundException("Cart not found for userId=" + userId, request.getRequestURI());
        }
        log.debug("Cart cleared successfully for userId={}", userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/total")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Cart total", description = "Calculates the total value of items in the user's cart.")
    public ResponseEntity<Double> calculateCartTotal(@PathVariable Long userId) {
        log.info("Calculating cart total for userId={}", userId);
        Double total = cartService.calculateCartTotal(userId);
        if (total == null) {
            log.error("Cart not found for userId={}", userId);
            throw new ResourceNotFoundException("Cart not found for userId=" + userId, request.getRequestURI());
        }
        log.debug("Cart total for userId={} is {}", userId, total);
        return ResponseEntity.ok(total);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Get all carts (paginated)",
            description = "Fetch all carts with pagination and sorting support. Requires ADMIN or MASTER role.",
            parameters = {
                    @Parameter(name = "page", description = "Page number (0-based index)", example = "0"),
                    @Parameter(name = "size", description = "Number of records per page", example = "10"),
                    @Parameter(name = "sort", description = "Sorting criteria in format: property,(asc|desc)", example = "createdDate,desc")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Carts retrieved successfully"),
                    @ApiResponse(responseCode = "404", description = "No carts found", content = @Content),
                    @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid JWT", content = @Content),
                    @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient role", content = @Content)
            })
    public Page<Cart> getAllCarts(Pageable pageable) {
        log.info("Fetching all carts with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Cart> carts = cartService.getAllCartsPaged(pageable);
        log.debug("Paged carts retrieved: {}", carts);
        return carts;
    }

    /**
     * Get paginated checkouts for a user
     */
    @GetMapping("/user/{userId}/checkouts")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Get User Checkouts (Paginated)", description = "Retrieves checkouts for a specific user in paginated format")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Checkouts retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No checkouts found for user")
    })
    public ResponseEntity<Page<Checkout>> getCheckoutsByUserPaged(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        log.info("Controller: Fetching checkouts for userId={}", userId);
        Page<Checkout> checkouts = cartService.getCheckoutsByUserPaged(userId, pageable);
        return ResponseEntity.ok(checkouts);
        // Returns paginated list of checkouts for the user
    }

    /**
     * Get all carts in paginated format
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Get All Carts (Paginated)", description = "Retrieves all carts with pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Carts retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No carts found")
    })
    public ResponseEntity<Page<Cart>> getAllCartsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        log.info("Controller: Fetching all carts");
        Page<Cart> carts = cartService.getAllCartsPaged(pageable);
        return ResponseEntity.ok(carts);
        // Returns paginated list of all carts
    }
}
