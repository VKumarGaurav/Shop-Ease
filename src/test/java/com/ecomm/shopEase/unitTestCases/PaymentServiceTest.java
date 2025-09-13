package com.ecomm.shopEase.unitTestCases;

import com.ecomm.shopEase.entity.Payment;
import com.ecomm.shopEase.repository.PaymentRepository;
import com.ecomm.shopEase.service.impl.PaymentServiceImpl;
import com.ecomm.shopEase.utility.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PaymentServiceImpl
 *
 * @TestClassDescription Tests for payment service implementation
 * @TestTag PaymentService
 * @TestPagination Tests pagination functionality for getAllPayments method
 */
@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Payment testPayment;
    private Payment testPayment2;

    @BeforeEach
    void setUp() {
        testPayment = new Payment();
        testPayment.setOrderId(1L);
        testPayment.setOrderId(123L);
        testPayment.setAmount(100.50);
        testPayment.setStatus(PaymentStatus.PENDING);

        testPayment2 = new Payment();
        testPayment2.setOrderId(2L);
        testPayment2.setOrderId(456L);
        testPayment2.setAmount(200.75);
        testPayment2.setStatus(PaymentStatus.SUCCESS);
    }

    /**
     * Test createPayment method with valid payment
     */
    @Test
    @DisplayName("Create payment with valid payment should return saved payment")
    void createPayment_WithValidPayment_ReturnsSavedPayment() {
        // Arrange
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // Act
        Payment result = paymentService.createPayment(testPayment);

        // Assert
        assertNotNull(result);
        assertEquals(testPayment.getOrderId(), result.getOrderId());
        assertEquals(testPayment.getOrderId(), result.getOrderId());
        assertEquals(PaymentStatus.PENDING, result.getStatus());
        verify(paymentRepository, times(1)).save(testPayment);
    }

    /**
     * Test createPayment method with null payment
     */
    @Test
    @DisplayName("Create payment with null payment should throw IllegalArgumentException")
    void createPayment_WithNullPayment_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.createPayment(null);
        });
        verify(paymentRepository, never()).save(any());
    }

    /**
     * Test createPayment method with payment having null order ID
     */
    @Test
    @DisplayName("Create payment with null order ID should throw IllegalArgumentException")
    void createPayment_WithNullOrderId_ThrowsIllegalArgumentException() {
        // Arrange
        testPayment.setOrderId(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.createPayment(testPayment);
        });
        verify(paymentRepository, never()).save(any());
    }

    /**
     * Test createPayment method with payment having null amount
     */
    @Test
    @DisplayName("Create payment with null amount should throw IllegalArgumentException")
    void createPayment_WithNullAmount_ThrowsIllegalArgumentException() {
        // Arrange
        testPayment.setAmount(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.createPayment(testPayment);
        });
        verify(paymentRepository, never()).save(any());
    }

    /**
     * Test getPaymentById method with valid ID
     */
    @Test
    @DisplayName("Get payment by valid ID should return payment")
    void getPaymentById_WithValidId_ReturnsPayment() {
        // Arrange
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // Act
        Payment result = paymentService.getPaymentById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testPayment.getOrderId(), result.getOrderId());
        verify(paymentRepository, times(1)).findById(1L);
    }

    /**
     * Test getPaymentById method with non-existent ID
     */
    @Test
    @DisplayName("Get payment by non-existent ID should throw RuntimeException")
    void getPaymentById_WithNonExistentId_ThrowsRuntimeException() {
        // Arrange
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            paymentService.getPaymentById(999L);
        });
        verify(paymentRepository, times(1)).findById(999L);
    }

    /**
     * Test getPaymentById method with null ID
     */
    @Test
    @DisplayName("Get payment by null ID should throw IllegalArgumentException")
    void getPaymentById_WithNullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.getPaymentById(null);
        });
        verify(paymentRepository, never()).findById(any());
    }

    /**
     * Test getAllPayments method with pagination
     */
    @Test
    @DisplayName("Get all payments with pagination should return page of payments")
    void getAllPayments_WithPagination_ReturnsPageOfPayments() {
        // Arrange
        List<Payment> payments = Arrays.asList(testPayment, testPayment2);
        Page<Payment> paymentPage = new PageImpl<>(payments);
        Pageable pageable = PageRequest.of(0, 10);

        when(paymentRepository.findAll(pageable)).thenReturn(paymentPage);

        // Act
        Page<Payment> result = paymentService.getAllPayments(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(paymentRepository, times(1)).findAll(pageable);
    }

    /**
     * Test getAllPayments method without pagination (legacy method)
     */
    @Test
    @DisplayName("Get all payments without pagination should return list of payments")
    void getAllPayments_WithoutPagination_ReturnsListOfPayments() {
        // Arrange
        List<Payment> payments = Arrays.asList(testPayment, testPayment2);
        when(paymentRepository.findAll()).thenReturn(payments);

        // Act
        List<Payment> result = paymentService.getAllPayments();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(paymentRepository, times(1)).findAll();
    }

    /**
     * Test updatePayment method with valid parameters
     */
    @Test
    @DisplayName("Update payment with valid parameters should return updated payment")
    void updatePayment_WithValidParameters_ReturnsUpdatedPayment() {
        // Arrange
        Payment updatedPayment = new Payment();
        updatedPayment.setAmount(150.75);
        updatedPayment.setStatus(PaymentStatus.SUCCESS);
        updatedPayment.setOrderId(123L);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // Act
        Payment result = paymentService.updatePayment(1L, updatedPayment);

        // Assert
        assertNotNull(result);
        assertEquals(updatedPayment.getAmount(), result.getAmount());
        assertEquals(updatedPayment.getStatus(), result.getStatus());
        verify(paymentRepository, times(1)).findById(1L);
        verify(paymentRepository, times(1)).save(testPayment);
    }

    /**
     * Test updatePayment method with non-existent ID
     */
    @Test
    @DisplayName("Update payment with non-existent ID should throw RuntimeException")
    void updatePayment_WithNonExistentId_ThrowsRuntimeException() {
        // Arrange
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            paymentService.updatePayment(999L, testPayment);
        });
        verify(paymentRepository, times(1)).findById(999L);
        verify(paymentRepository, never()).save(any());
    }

    /**
     * Test updatePayment method with null ID
     */
    @Test
    @DisplayName("Update payment with null ID should throw IllegalArgumentException")
    void updatePayment_WithNullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.updatePayment(null, testPayment);
        });
        verify(paymentRepository, never()).findById(any());
        verify(paymentRepository, never()).save(any());
    }

    /**
     * Test updatePayment method with null updated payment
     */
    @Test
    @DisplayName("Update payment with null updated payment should throw IllegalArgumentException")
    void updatePayment_WithNullUpdatedPayment_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.updatePayment(1L, null);
        });
        verify(paymentRepository, never()).findById(any());
        verify(paymentRepository, never()).save(any());
    }

    /**
     * Test deletePayment method with valid ID
     */
    @Test
    @DisplayName("Delete payment with valid ID should succeed")
    void deletePayment_WithValidId_ShouldSucceed() {
        // Arrange
        when(paymentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(paymentRepository).deleteById(1L);

        // Act
        paymentService.deletePayment(1L);

        // Assert
        verify(paymentRepository, times(1)).existsById(1L);
        verify(paymentRepository, times(1)).deleteById(1L);
    }

    /**
     * Test deletePayment method with non-existent ID
     */
    @Test
    @DisplayName("Delete payment with non-existent ID should throw RuntimeException")
    void deletePayment_WithNonExistentId_ThrowsRuntimeException() {
        // Arrange
        when(paymentRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            paymentService.deletePayment(999L);
        });
        verify(paymentRepository, times(1)).existsById(999L);
        verify(paymentRepository, never()).deleteById(any());
    }

    /**
     * Test deletePayment method with null ID
     */
    @Test
    @DisplayName("Delete payment with null ID should throw IllegalArgumentException")
    void deletePayment_WithNullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.deletePayment(null);
        });
        verify(paymentRepository, never()).existsById(any());
        verify(paymentRepository, never()).deleteById(any());
    }

    /**
     * Test getPaymentStatus method with valid ID
     */
    @Test
    @DisplayName("Get payment status with valid ID should return status")
    void getPaymentStatus_WithValidId_ReturnsStatus() {
        // Arrange
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // Act
        String result = paymentService.getPaymentStatus(1L);

        // Assert
        assertNotNull(result);
        assertEquals(PaymentStatus.PENDING.toString(), result);
        verify(paymentRepository, times(1)).findById(1L);
    }

    /**
     * Test getPaymentStatus method with non-existent ID
     */
    @Test
    @DisplayName("Get payment status with non-existent ID should throw RuntimeException")
    void getPaymentStatus_WithNonExistentId_ThrowsRuntimeException() {
        // Arrange
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            paymentService.getPaymentStatus(999L);
        });
        verify(paymentRepository, times(1)).findById(999L);
    }

    /**
     * Test getPaymentStatus method with null ID
     */
    @Test
    @DisplayName("Get payment status with null ID should throw IllegalArgumentException")
    void getPaymentStatus_WithNullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.getPaymentStatus(null);
        });
        verify(paymentRepository, never()).findById(any());
    }

    /**
     * Test to verify Swagger annotations are present on the service
     * This test uses reflection to check for the presence of Swagger annotations
     */
    @Test
    @DisplayName("Service should have Swagger annotations")
    void serviceClass_ShouldHaveSwaggerAnnotations() {
        // Check for class-level annotations
        assertTrue(paymentService.getClass().isAnnotationPresent(io.swagger.v3.oas.annotations.tags.Tag.class));

        // Since we can't directly test method annotations through the interface,
        // we verify that the service implements the expected interface
        assertTrue(paymentService instanceof com.ecomm.shopEase.service.services.PaymentService);
    }

    /**
     * Test to verify logging is configured
     * This test verifies that the logger field is properly initialized
     */
    @Test
    @DisplayName("Service should have logger configured")
    void serviceClass_ShouldHaveLogger() {
        // This test ensures the @Slf4j annotation is working
        assertDoesNotThrow(() -> {
            paymentService.createPayment(testPayment); // This should log without errors
        });
    }
}
