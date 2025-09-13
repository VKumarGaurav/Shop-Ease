package com.ecomm.shopEase.event.consumers;

import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {

    @KafkaListener(topics = "order-events", groupId = "ecomm-group")
    public void consume(String message) {
        System.out.println("📥 Consumed message: " + message);

        // Example: parse event and call inventory/payment/shipping services
        // OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
    }
}
