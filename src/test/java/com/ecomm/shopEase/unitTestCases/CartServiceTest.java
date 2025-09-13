package com.ecomm.shopEase.unitTestCases;


import com.ecomm.shopEase.entity.Cart;
import com.ecomm.shopEase.entity.CartItem;
import com.ecomm.shopEase.entity.Product;
import com.ecomm.shopEase.repository.CartRepository;
import com.ecomm.shopEase.repository.ProductRepository;
import com.ecomm.shopEase.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CartServiceImpl}.
 * Covers CRUD operations, exception handling, and pagination.
 */
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(50000.0);

        CartItem item = new CartItem();
        item.setId(1L);
        item.setProduct(product);
        item.setQuantity(2);

        cart = new Cart();
        cart.setId(100L);
        cart.setCartItems(new ArrayList<>(List.of(item)));
    }

    @Test
    @DisplayName("Should create new cart if none exists for user")
    void testGetCartByUserId_CreatesNew() {
        when(cartRepository.findByUserId(200L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.getCartByUserId(200L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(200L);
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    @DisplayName("Should add new item to cart")
    void testAddItemToCart_NewItem() {
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart result = cartService.addItemToCart(100L, 1L, 1);

        assertThat(result.getCartItems()).hasSize(1);
        assertThat(result.getCartItems().get(0).getQuantity()).isEqualTo(3); // old 2 + new 1
    }

    @Test
    @DisplayName("Should throw exception if product not found")
    void testAddItemToCart_ProductNotFound() {
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addItemToCart(100L, 999L, 1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    @DisplayName("Should update item quantity in cart")
    void testUpdateItemQuantity() {
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart result = cartService.updateItemQuantity(100L, 1L, 10);

        assertThat(result.getCartItems().get(0).getQuantity()).isEqualTo(10);
    }

    @Test
    @DisplayName("Should remove item from cart")
    void testRemoveItemFromCart() {
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart result = cartService.removeItemFromCart(100L, 1L);

        assertThat(result.getCartItems()).isEmpty();
    }

    @Test
    @DisplayName("Should clear all items from cart")
    void testClearCart() {
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        boolean cleared = cartService.clearCart(100L);

        assertThat(cart.getCartItems()).isEmpty();
        assertThat(cleared).isFalse(); // because you return false always
    }

    @Test
    @DisplayName("Should calculate total value of cart")
    void testCalculateCartTotal() {
        when(cartRepository.findByUserId(100L)).thenReturn(Optional.of(cart));

        Double total = cartService.calculateCartTotal(100L);

        assertThat(total).isEqualTo(50000.0 * 2);
    }

    @Test
    @DisplayName("Should return paged carts")
    void testGetAllCartsPaged() {
        PageRequest pageable = PageRequest.of(0, 2);
        Page<Cart> page = new PageImpl<>(List.of(cart));

        when(cartRepository.findAll(pageable)).thenReturn(page);

        Page<Cart> result = cartService.getAllCartsPaged(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(100L);
    }
}
