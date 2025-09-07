package com.ecomm.shopEase.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payment_methods")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID of the user who owns this payment method.
     */
    @NotNull(message = "User ID is required")
    @Column(nullable = false)
    private Long userId;

    /**
     * Type of payment method (e.g., CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, COD).
     */
    @NotBlank(message = "Payment type is required")
    @Size(max = 30, message = "Payment type must not exceed 30 characters")
    @Column(nullable = false, length = 30)
    private String type;

    /**
     * Provider or brand (e.g., VISA, MasterCard, PhonePe, Paytm).
     */
    @Size(max = 50, message = "Provider name must not exceed 50 characters")
    private String provider;

    /**
     * Masked details for display (e.g., "**** **** **** 1234").
     * For card types, should be last 4 digits; for UPI, masked ID.
     */
    @Pattern(regexp = "^[a-zA-Z0-9*\\s@._-]*$",
            message = "Details may only contain alphanumeric characters, spaces, and symbols (*, @, ., _, -)")
    @Size(max = 100, message = "Details must not exceed 100 characters")
    private String details;

    /**
     * Flag to mark if this is the user’s default payment method.
     */
    @Column(nullable = false)
    private boolean isDefault = false;
}
