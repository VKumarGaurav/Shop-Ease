package com.ecomm.shopEase.service.slackService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SlackService {

    @Value("${slack.webhook-url}")
    private String webhookUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendAlert(String message) {
        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("text", message);
            restTemplate.postForObject(webhookUrl, payload, String.class);
            log.info("Slack alert sent: {}", message);
        } catch (Exception e) {
            log.error("Failed to send Slack alert: {}", e.getMessage());
        }
    }
}

// slackService.sendAlert("Payment failed for order " + orderId + " by user " + userId);
//write a ready-to-use NotificationService that wraps Email + SMS + Slack with async + retries +
// logging for you to plug directly into your project.