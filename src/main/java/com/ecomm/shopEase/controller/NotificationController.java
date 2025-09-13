package com.ecomm.shopEase.controller;

import com.ecomm.shopEase.dto.NotificationRequest;
import com.ecomm.shopEase.dto.NotificationResponse;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.service.services.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * REST Controller for managing notifications (Email, SMS, Slack)
 * Supports sending notifications and fetching notification history.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notification Controller", description = "APIs for sending and retrieving notifications")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Send a notification (Email, SMS, Slack).
     */
    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Send Notification", description = "Send a notification to user via Email, SMS, or Slack")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notification sent successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid notification request"),
            @ApiResponse(responseCode = "500", description = "Failed to send notification")
    })
    public ResponseEntity<NotificationResponse> sendNotification(
            @Valid @RequestBody NotificationRequest request) {

        log.info("Received notification request: type={}, to={}", request.getType(), request.getTo());
        NotificationResponse response;
        try {
            response = notificationService.sendNotification(request);
            log.debug("Notification response: {}", response);
        } catch (Exception e) {
            log.error("Error sending notification", e);
            throw new BadRequestException("Failed to send notification: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
        // Returns the status of the sent notification
    }

    /**
     * Get all sent notifications (paginated).
     */
    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Get Notification History", description = "Retrieve all sent notifications in paginated format")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notifications retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid page parameters")
    })
    public ResponseEntity<Page<NotificationResponse>> getNotificationHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size <= 0) {
            log.error("Invalid pagination parameters: page={}, size={}", page, size);
            throw new BadRequestException("Page index must be >= 0 and size must be > 0");
        }

        log.info("Fetching notification history: page={}, size={}", page, size);

        // Mock data for demonstration (replace with service call)
        List<NotificationResponse> notifications = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            notifications.add(new NotificationResponse(
                    "user" + i + "@example.com",
                    "EMAIL",
                    "SENT",
                    null
            ));
        }

        int start = Math.min(page * size, notifications.size());
        int end = Math.min(start + size, notifications.size());
        List<NotificationResponse> pagedList = notifications.subList(start, end);

        Page<NotificationResponse> pagedNotifications = new PageImpl<>(pagedList, PageRequest.of(page, size), notifications.size());

        log.debug("Returning {} notifications out of {}", pagedList.size(), notifications.size());
        return ResponseEntity.ok(pagedNotifications);
        // Returns paginated list of sent notifications
    }
}

