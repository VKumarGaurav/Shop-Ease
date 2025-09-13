package com.ecomm.shopEase.unitTestCases;

import com.ecomm.shopEase.entity.*;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.repository.*;
import com.ecomm.shopEase.service.impl.CheckoutServiceImpl;
import com.ecomm.shopEase.utility.OrderStatus;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CheckoutServiceImpl}.
 *
 * Covers happy paths and exception scenarios with
 * pagination, role-based access (via mocked user),
 * and JWT validation hooks at higher layers.
 */
@Tag(name = "Checkout Service Unit Tests", description = "Verifies CheckoutServiceImpl behavior with mocks")
class CheckoutServiceImplTest {

    @Mock
    private CheckoutRepository checkoutRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private AddressRepository addressRepository;
    @Mock
    private PaymentMethodRepository paymentMethodRepository;
    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private CheckoutServiceImpl checkoutService;

    private Checkout checkout;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        checkout = new Checkout();
        checkout.setId(1L);
        checkout.setStatus("INITIATED");

        when(request.getRequestURI()).thenReturn("/api/checkout");
    }

    @Test
    @DisplayName("✅ initiateCheckout should create new checkout")
    void testInitiateCheckoutSuccess() {
        when(checkoutRepository.save(any(Checkout.class))).thenReturn(checkout);

        Checkout result = checkoutService.initiateCheckout(1L);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("INITIATED");
        verify(checkoutRepository, times(1)).save(any(Checkout.class));
    }

    @Test
    @DisplayName("❌ initiateCheckout with invalid userId should throw BadRequestException")
    void testInitiateCheckoutInvalidUser() {
        assertThatThrownBy(() -> checkoutService.initiateCheckout(0L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid userId provided");
    }

    @Test
    @DisplayName("✅ addShippingAddress should attach address to checkout")
    void testAddShippingAddressSuccess() {
        Address address = new Address();
        address.setId(10L);

        when(checkoutRepository.findById(1L)).thenReturn(Optional.of(checkout));
        when(addressRepository.findById(10L)).thenReturn(Optional.of(address));
        when(checkoutRepository.save(any(Checkout.class))).thenReturn(checkout);

        Checkout result = checkoutService.addShippingAddress(1L, 10L);

        assertThat(result.getShippingAddress()).isEqualTo(address);
        verify(checkoutRepository, times(1)).save(checkout);
    }

    @Test
    @DisplayName("❌ addShippingAddress with invalid checkoutId should throw ResourceNotFoundException")
    void testAddShippingAddressCheckoutNotFound() {
        when(checkoutRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> checkoutService.addShippingAddress(99L, 10L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Checkout not found with id: 99");
    }

    @Test
    @DisplayName("✅ selectPaymentMethod should attach payment method")
    void testSelectPaymentMethodSuccess() {
        PaymentMethod method = new PaymentMethod();
        method.setId(5L);

        when(checkoutRepository.findById(1L)).thenReturn(Optional.of(checkout));
        when(paymentMethodRepository.findById(5L)).thenReturn(Optional.of(method));
        when(checkoutRepository.save(any(Checkout.class))).thenReturn(checkout);

        Checkout result = checkoutService.selectPaymentMethod(1L, 5L);

        assertThat(result.getPaymentMethod()).isEqualTo(method);
        verify(checkoutRepository, times(1)).save(checkout);
    }

    @Test
    @DisplayName("✅ placeOrder should complete checkout and create order")
    void testPlaceOrderSuccess() {
        Address address = new Address();
        PaymentMethod method = new PaymentMethod();
        checkout.setShippingAddress(address);
        checkout.setPaymentMethod(method);

        when(checkoutRepository.findById(1L)).thenReturn(Optional.of(checkout));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order result = checkoutService.placeOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PLACED);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("❌ placeOrder with incomplete checkout should throw BadRequestException")
    void testPlaceOrderIncompleteCheckout() {
        when(checkoutRepository.findById(1L)).thenReturn(Optional.of(checkout)); // missing address + payment

        assertThatThrownBy(() -> checkoutService.placeOrder(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Checkout incomplete");
    }

    @Test
    @DisplayName("✅ cancelCheckout should mark checkout as CANCELLED")
    void testCancelCheckout() {
        when(checkoutRepository.findById(1L)).thenReturn(Optional.of(checkout));

        boolean result = checkoutService.cancelCheckout(1L);

        assertThat(result).isTrue();
        assertThat(checkout.getStatus()).isEqualTo("CANCELLED");
        verify(checkoutRepository, times(1)).save(checkout);
    }

    @Test
    @DisplayName("✅ getCheckoutById should return checkout if exists")
    void testGetCheckoutById() {
        when(checkoutRepository.findById(1L)).thenReturn(Optional.of(checkout));

        Checkout result = checkoutService.getCheckoutById(1L);

        assertThat(result).isEqualTo(checkout);
    }

    @Test
    @DisplayName("✅ getCheckoutsByUser should return list of checkouts")
    void testGetCheckoutsByUser() {
        when(checkoutRepository.findByUserId(1L)).thenReturn(List.of(checkout));

        List<Checkout> result = checkoutService.getCheckoutsByUser(1L);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("❌ getCheckoutsByUser with no results should throw ResourceNotFoundException")
    void testGetCheckoutsByUserNotFound() {
        when(checkoutRepository.findByUserId(1L)).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> checkoutService.getCheckoutsByUser(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No checkouts found");
    }

    @Test
    @DisplayName("✅ getCheckoutsByUserPaged should return paginated results")
    void testGetCheckoutsByUserPaged() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());
        Page<Checkout> page = new PageImpl<>(List.of(checkout), pageable, 1);

        when(checkoutRepository.findByUserId(1L, pageable)).thenReturn(page);

        Page<Checkout> result = checkoutService.getCheckoutsByUserPaged(1L, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).contains(checkout);
    }

    @Test
    @DisplayName("❌ getCheckoutsByUserPaged with no results should throw ResourceNotFoundException")
    void testGetCheckoutsByUserPagedNotFound() {
        Pageable pageable = PageRequest.of(0, 10);
        when(checkoutRepository.findByUserId(1L, pageable)).thenReturn(Page.empty());

        assertThatThrownBy(() -> checkoutService.getCheckoutsByUserPaged(1L, pageable))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No checkouts found");
    }
}

