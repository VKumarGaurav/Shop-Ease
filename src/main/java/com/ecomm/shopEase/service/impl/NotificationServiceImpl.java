package com.ecomm.shopEase.service.impl;

import com.ecomm.shopEase.dto.NotificationRequest;
import com.ecomm.shopEase.dto.NotificationResponse;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.service.services.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.util.ArrayList;
import java.util.List;

import static com.ecomm.shopEase.utility.NotificationType.*;

@Slf4j
@Service
@Tag(name = "Notification Service Implementation", description = "Implements email, SMS, Slack notifications with logging and exceptions")
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${twilio.account-sid}")
    private String twilioSid;

    @Value("${twilio.auth-token}")
    private String twilioAuthToken;

    @Value("${twilio.from-number}")
    private String twilioFrom;

    @Value("${slack.webhook-url}")
    private String slackWebhookUrl;

    // Mock storage for demo; replace with DB repository
    private final List<NotificationResponse> notificationHistory = new ArrayList<>();


    public NotificationServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
        Twilio.init(twilioSid, twilioAuthToken);
    }

    @Override
    public NotificationResponse sendEmail(String to, String subject, String body) {
        log.info("Sending email to {}", to);
        try {
            if (to == null || subject == null || body == null) {
                throw new BadRequestException("Email 'to', subject, or body cannot be null");
            }

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            log.info("Email sent successfully to {}", to);

            NotificationResponse response = new NotificationResponse(to, "EMAIL", "SENT");
            notificationHistory.add(response);
            return response;

        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            NotificationResponse response = new NotificationResponse(to, "EMAIL", "FAILED");
            notificationHistory.add(response);
            return response;
        }
    }

    @Override
    public NotificationResponse sendSms(String to, String messageBody) {
        log.info("Sending SMS to {}", to);
        try {
            if (to == null || messageBody == null) {
                throw new BadRequestException("SMS 'to' or message cannot be null");
            }

            Message message = Message.creator(
                    new PhoneNumber(to),
                    new PhoneNumber(twilioFrom),
                    messageBody
            ).create();

            log.info("SMS sent successfully: SID={}", message.getSid());
            NotificationResponse response = new NotificationResponse(to, "SMS", "SENT");
            notificationHistory.add(response);
            return response;

        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", to, e.getMessage());
            NotificationResponse response = new NotificationResponse(to, "SMS", "FAILED");
            notificationHistory.add(response);
            return response;
        }
    }

    @Override
    public NotificationResponse sendSlack(String message) {
        log.info("Sending Slack notification");
        try {
            if (slackWebhookUrl == null || message == null) {
                throw new BadRequestException("Slack webhook URL or message cannot be null");
            }

            RestTemplate restTemplate = new RestTemplate();
            restTemplate.postForEntity(slackWebhookUrl, new SlackPayload(message), String.class);

            log.info("Slack notification sent successfully");
            NotificationResponse response = new NotificationResponse("SLACK_CHANNEL", "SLACK", "SENT");
            notificationHistory.add(response);
            return response;

        } catch (Exception e) {
            log.error("Failed to send Slack notification: {}", e.getMessage());
            NotificationResponse response = new NotificationResponse("SLACK_CHANNEL", "SLACK", "FAILED");
            notificationHistory.add(response);
            return response;
        }
    }

    @Override
    public Page<NotificationResponse> getNotifications(int page, int size) {
        log.debug("Fetching notifications page={} size={}", page, size);
        int start = Math.min(page * size, notificationHistory.size());
        int end = Math.min(start + size, notificationHistory.size());
        return new PageImpl<>(notificationHistory.subList(start, end), PageRequest.of(page, size), notificationHistory.size());
    }

    @Override
    public List<NotificationResponse> sendBulkNotifications(List<NotificationRequest> requests) {
        log.info("Sending bulk notifications, count={}", requests.size());
        List<NotificationResponse> responses = new ArrayList<>();
        for (NotificationRequest req : requests) {
            switch (req.getType()) {
                case EMAIL -> responses.add(sendEmail(req.getTo(), req.getSubject(), req.getMessage()));
                case SMS -> responses.add(sendSms(req.getTo(), req.getMessage()));
                case SLACK -> responses.add(sendSlack(req.getMessage()));
                default -> log.warn("Unsupported notification type: {}", req.getType());
            }
        }
        return responses;
    }

    /**
     * Send a single notification.
     */
    @Override
    public NotificationResponse sendNotification(@Valid NotificationRequest request) {
        log.info("Sending {} notification to {}", request.getType(), request.getTo());
        NotificationResponse response = new NotificationResponse();
        response.setTo(request.getTo());
        response.setType(String.valueOf(request.getType()));

        try {
            switch (request.getType().toUpperCase()) {
                case "EMAIL":
                    sendEmail(request);
                    response.setStatus("SENT");
                    break;
                case "SMS":
                    // TODO: integrate Twilio/Nexmo SMS
                    log.debug("SMS sending not yet implemented");
                    response.setStatus("PENDING");
                    break;
                case "SLACK":
                    // TODO: integrate Slack/Webhook
                    log.debug("Slack sending not yet implemented");
                    response.setStatus("PENDING");
                    break;
                default:
                    throw new BadRequestException("Unsupported notification type: " + request.getType());
            }
        } catch (Exception e) {
            log.error("Failed to send {} notification to {}", request.getType(), request.getTo(), e);
            response.setStatus("FAILED");
            response.setMessage(e.getMessage());
        }

        log.debug("Notification response: {}", response);
        return response;
    }

    private void sendEmail(NotificationRequest request) {
        if (request.getTo() == null || request.getMessage() == null) {
            throw new BadRequestException("Email recipient or message cannot be null");
        }

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(request.getTo());
        mailMessage.setSubject(request.getSubject() != null ? request.getSubject() : "Notification from ShopEase");
        mailMessage.setText(request.getMessage());

        mailSender.send(mailMessage);
        log.info("Email sent successfully to {}", request.getTo());
    }

    // Inner static class for Slack payload
    private static class SlackPayload {
        private final String text;

        public SlackPayload(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }
}

