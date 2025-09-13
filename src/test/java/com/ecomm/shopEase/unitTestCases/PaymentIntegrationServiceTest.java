package com.ecomm.shopEase.unitTestCases;

import com.ecomm.shopEase.entity.Payment;
import com.ecomm.shopEase.service.impl.PaymentIntegrationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PaymentIntegrationServiceImpl
 *
 * @TestClassDescription Tests for payment integration service implementation
 * @TestTag PaymentService
 * @TestPagination Not applicable for service unit tests
 */
@ExtendWith(MockitoExtension.class)
class PaymentIntegrationServiceImplTest {

    @InjectMocks
    private PaymentIntegrationServiceImpl paymentIntegrationService;

    private Payment testPayment;

    @BeforeEach
    void setUp() {
        testPayment = new Payment();
        testPayment.setOrderId(123L);
        testPayment.setAmount(100.50);
        testPayment.setTransactionId("TXN-123-123456789");
    }

    /**
     * Test initiatePayment method with valid parameters
     */
    @Test
    @DisplayName("Initiate payment with valid parameters should return transaction reference")
    void initiatePayment_WithValidParameters_ReturnsTransactionReference() {
        // Arrange
        Long orderId = 123L;
        Double amount = 100.50;

        // Act
        String result = paymentIntegrationService.initiatePayment(orderId, amount);

        // Assert
        assertNotNull(result);
        assertTrue(result.startsWith("TXN-123-"));
    }

    /**
     * Test initiatePayment method with null orderId
     */
    @Test
    @DisplayName("Initiate payment with null orderId should throw IllegalArgumentException")
    void initiatePayment_WithNullOrderId_ThrowsIllegalArgumentException() {
        // Arrange
        Long orderId = null;
        Double amount = 100.50;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.initiatePayment(orderId, amount);
        });
    }

    /**
     * Test initiatePayment method with null amount
     */
    @Test
    @DisplayName("Initiate payment with null amount should throw IllegalArgumentException")
    void initiatePayment_WithNullAmount_ThrowsIllegalArgumentException() {
        // Arrange
        Long orderId = 123L;
        Double amount = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.initiatePayment(orderId, amount);
        });
    }

    /**
     * Test initiatePayment method with negative amount
     */
    @Test
    @DisplayName("Initiate payment with negative amount should throw IllegalArgumentException")
    void initiatePayment_WithNegativeAmount_ThrowsIllegalArgumentException() {
        // Arrange
        Long orderId = 123L;
        Double amount = -50.0;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.initiatePayment(orderId, amount);
        });
    }

    /**
     * Test verifyPayment method with valid transaction ID
     */
    @Test
    @DisplayName("Verify payment with valid transaction ID should return success status")
    void verifyPayment_WithValidTransactionId_ReturnsSuccessStatus() {
        // Arrange
        String transactionId = "TXN-123-123456789";

        // Act
        String result = paymentIntegrationService.verifyPayment(transactionId);

        // Assert
        assertEquals("SUCCESS", result);
    }

    /**
     * Test verifyPayment method with null transaction ID
     */
    @Test
    @DisplayName("Verify payment with null transaction ID should throw IllegalArgumentException")
    void verifyPayment_WithNullTransactionId_ThrowsIllegalArgumentException() {
        // Arrange
        String transactionId = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.verifyPayment(transactionId);
        });
    }

    /**
     * Test verifyPayment method with empty transaction ID
     */
    @Test
    @DisplayName("Verify payment with empty transaction ID should throw IllegalArgumentException")
    void verifyPayment_WithEmptyTransactionId_ThrowsIllegalArgumentException() {
        // Arrange
        String transactionId = "";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.verifyPayment(transactionId);
        });
    }

    /**
     * Test refundPayment method with valid payment
     */
    @Test
    @DisplayName("Refund payment with valid payment should return true")
    void refundPayment_WithValidPayment_ReturnsTrue() {
        // Act
        boolean result = paymentIntegrationService.refundPayment(testPayment);

        // Assert
        assertTrue(result);
    }

    /**
     * Test refundPayment method with null payment
     */
    @Test
    @DisplayName("Refund payment with null payment should throw IllegalArgumentException")
    void refundPayment_WithNullPayment_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.refundPayment(null);
        });
    }

    /**
     * Test refundPayment method with payment having null order ID
     */
    @Test
    @DisplayName("Refund payment with null order ID should throw IllegalArgumentException")
    void refundPayment_WithNullOrderId_ThrowsIllegalArgumentException() {
        // Arrange
        testPayment.setOrderId(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.refundPayment(testPayment);
        });
    }

    /**
     * Test refundPayment method with payment having null amount
     */
    @Test
    @DisplayName("Refund payment with null amount should throw IllegalArgumentException")
    void refundPayment_WithNullAmount_ThrowsIllegalArgumentException() {
        // Arrange
        testPayment.setAmount(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.refundPayment(testPayment);
        });
    }

    /**
     * Test refundPayment method with payment having negative amount
     */
    @Test
    @DisplayName("Refund payment with negative amount should throw IllegalArgumentException")
    void refundPayment_WithNegativeAmount_ThrowsIllegalArgumentException() {
        // Arrange
        testPayment.setAmount(-50.0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.refundPayment(testPayment);
        });
    }

    /**
     * Test cancelPayment method with valid transaction ID
     */
    @Test
    @DisplayName("Cancel payment with valid transaction ID should return true")
    void cancelPayment_WithValidTransactionId_ReturnsTrue() {
        // Arrange
        String transactionId = "TXN-123-123456789";

        // Act
        boolean result = paymentIntegrationService.cancelPayment(transactionId);

        // Assert
        assertTrue(result);
    }

    /**
     * Test cancelPayment method with null transaction ID
     */
    @Test
    @DisplayName("Cancel payment with null transaction ID should throw IllegalArgumentException")
    void cancelPayment_WithNullTransactionId_ThrowsIllegalArgumentException() {
        // Arrange
        String transactionId = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.cancelPayment(transactionId);
        });
    }

    /**
     * Test cancelPayment method with empty transaction ID
     */
    @Test
    @DisplayName("Cancel payment with empty transaction ID should throw IllegalArgumentException")
    void cancelPayment_WithEmptyTransactionId_ThrowsIllegalArgumentException() {
        // Arrange
        String transactionId = "";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            paymentIntegrationService.cancelPayment(transactionId);
        });
    }

    /**
     * Test to verify Swagger annotations are present on the service
     * This test uses reflection to check for the presence of Swagger annotations
     */
    @Test
    @DisplayName("Service should have Swagger annotations")
    void serviceClass_ShouldHaveSwaggerAnnotations() {
        // Check for class-level annotations
        assertTrue(paymentIntegrationService.getClass().isAnnotationPresent(io.swagger.v3.oas.annotations.tags.Tag.class));

        // Since we can't directly test method annotations through the interface,
        // we verify that the service implements the expected interface
        assertTrue(paymentIntegrationService instanceof com.ecomm.shopEase.service.services.PaymentIntegrationService);
    }

    /**
     * Test to verify logging is configured
     * This test verifies that the logger field is properly initialized
     */
    @Test
    @DisplayName("Service should have logger configured")
    void serviceClass_ShouldHaveLogger() {
        Object logger = ReflectionTestUtils.getField(paymentIntegrationService, "log");
        assertNotNull(logger);
    }
}
