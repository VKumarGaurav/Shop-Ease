package com.ecomm.shopEase.event.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private static final String TOPIC = "order-events";

    public void sendOrderEvent(OrderEvent event) {
        try {
            String message = event.toString(); // You may use JSON (Jackson ObjectMapper)
            kafkaTemplate.send(TOPIC, event.getOrderId(), message);
            System.out.println("✅ Sent event to Kafka: " + message);
        } catch (Exception e) {
            System.err.println("❌ Failed to send event: " + e.getMessage());
        }
    }
}
