package com.ecomm.shopEase.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic orderEventsTopic() {
        return TopicBuilder.name("order-events")
                .partitions(3)
                .replicas(1)
                .build();
    }
}

//
//Do you want me to extend this with multiple topics (e.g., payment-events, inventory-events)
//    for a more microservice-oriented setup, or keep a single topic (order-events) for now?

//Order Service → when order created → calls OrderProducer.sendOrderEvent(orderEvent).
//
//Inventory Service → OrderConsumer listens, reserves stock.
//
//Payment Service → listens for Order CREATED, initiates payment.
//
//Shipping Service → listens for Order PAID, dispatches shipment.