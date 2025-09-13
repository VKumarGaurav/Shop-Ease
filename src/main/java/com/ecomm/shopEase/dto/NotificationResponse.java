package com.ecomm.shopEase.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for returning notification status after sending.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "NotificationResponse", description = "Response object after sending a notification")
@Builder
public class NotificationResponse {

    @Schema(description = "Recipient email, phone, or Slack channel", example = "user@example.com")
    private String to;

    @Schema(description = "Notification type: EMAIL, SMS, SLACK", example = "EMAIL")
    private String type;

    @Schema(description = "Status of notification: SENT or FAILED", example = "SENT")
    private String status;

    @Schema(description = "Timestamp when notification was sent")
    private LocalDateTime sentAt = LocalDateTime.now();

    @NotBlank(message = "Message content is required")
    @Size(max = 2000, message = "Message cannot exceed 2000 characters")
    @Schema(description = "Message content to send", example = "Your order has been placed successfully!")
    private String message;


    public NotificationResponse(String to, String sms, String failed) {
    }

    public NotificationResponse(String s, String email, String sent, Object o) {
    }
}
