package com.ecomm.shopEase.event.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderEvent {
    private String orderId;
    private String status;  // e.g., CREATED, PAID, SHIPPED
    private Double amount;
}
