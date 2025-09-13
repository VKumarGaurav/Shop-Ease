package com.ecomm.shopEase.service.commService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    public void sendOrderConfirmation(String to, String orderId) {
        String subject = "Order Confirmation - " + orderId;
        String body = "Your order " + orderId + " has been placed successfully. Thank you for shopping with us!";
        sendEmail(to, subject, body);
    }

    public void sendShippingUpdate(String to, String orderId, String status) {
        String subject = "Shipping Update - " + orderId;
        String body = "Your order " + orderId + " is now " + status;
        sendEmail(to, subject, body);
    }

    public void sendPasswordReset(String to, String token) {
        String subject = "Password Reset Request";
        String body = "Use this link to reset your password: https://shop-ease.com/reset?token=" + token;
        sendEmail(to, subject, body);
    }
}


// After placing an order : emailService.sendOrderConfirmation(user.getEmail(), order.getId().toString());
// After shipping update : emailService.sendShippingUpdate(user.getEmail(), orderId, "Shipped");