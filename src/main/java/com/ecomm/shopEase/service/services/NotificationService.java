package com.ecomm.shopEase.service.services;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import com.ecomm.shopEase.dto.NotificationRequest;
import com.ecomm.shopEase.dto.NotificationResponse;

import java.util.List;

@Tag(name = "Notification Service", description = "Service interface for sending email, SMS, and Slack notifications")
public interface NotificationService {

    /**
     * Send an email notification.
     *
     * @param to Recipient email
     * @param subject Email subject
     * @param body Email content
     * @return NotificationResponse containing status
     */
    NotificationResponse sendEmail(String to, String subject, String body);

    /**
     * Send an SMS notification via Twilio.
     *
     * @param to Recipient phone number (E.164 format)
     * @param message SMS message body
     * @return NotificationResponse containing status
     */
    NotificationResponse sendSms(String to, String message);

    /**
     * Send a Slack notification to configured webhook.
     *
     * @param message Message to post in Slack channel
     * @return NotificationResponse containing status
     */
    NotificationResponse sendSlack(String message);

    /**
     * Get notification history (paginated).
     *
     * @param page Page index (0-based)
     * @param size Page size
     * @return Paginated list of sent notifications
     */
    Page<NotificationResponse> getNotifications(int page, int size);

    /**
     * Send a bulk notification request.
     *
     * @param requests List of NotificationRequest objects
     * @return List of NotificationResponse with status of each
     */
    List<NotificationResponse> sendBulkNotifications(List<NotificationRequest> requests);

    /**
     * Send a single notification request.
     *
     * @param request NotificationRequest object containing type, recipient, message, etc.
     * @return NotificationResponse with status of the notification
     */
    NotificationResponse sendNotification(@Valid NotificationRequest request);
}

