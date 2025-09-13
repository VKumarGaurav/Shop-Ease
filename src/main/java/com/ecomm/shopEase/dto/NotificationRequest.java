package com.ecomm.shopEase.dto;


import com.ecomm.shopEase.utility.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for sending notification requests (email, SMS, Slack).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "NotificationRequest", description = "Request object for sending notifications")
public class NotificationRequest {

    @NotBlank(message = "Notification type is required")
    @Schema(description = "Type of notification: EMAIL, SMS, SLACK", example = "EMAIL")
    private String type;

    @NotBlank(message = "Recipient is required")
    @Schema(description = "Recipient address (email, phone number, or Slack channel)", example = "user@example.com")
    private String to;

    @Size(max = 255, message = "Subject cannot exceed 255 characters")
    @Schema(description = "Subject for Email notifications (optional for SMS/Slack)", example = "Order Confirmation")
    private String subject;

    @NotBlank(message = "Message content is required")
    @Size(max = 2000, message = "Message cannot exceed 2000 characters")
    @Schema(description = "Message content to send", example = "Your order has been placed successfully!")
    private String message;

    // Optional fields for advanced usage (e.g., attachments, metadata)
    @Schema(description = "Additional metadata or custom parameters (optional)")
    private Object metadata;

    public NotificationType notificationType;
}

