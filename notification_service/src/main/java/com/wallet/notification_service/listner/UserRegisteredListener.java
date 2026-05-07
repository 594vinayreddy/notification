package com.wallet.notification_service.listner;

import com.wallet.notification_service.config.RabbitMQConfig;
import com.wallet.notification_service.event.UserRegisteredEvent;
import com.wallet.notification_service.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserRegisteredListener {

    private final EmailService emailService;

    public UserRegisteredListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues =RabbitMQConfig.NOTIFICATION_REGISTERED_QUEUE)
    public void handleUserRegistered(UserRegisteredEvent event) {
        System.out.println("Received user.registered event for: " + event.getEmail());
        try {
            emailService.sendWelcomeEmail(event.getEmail(), event.getFullName());
        } catch (Exception e) {
            System.err.println("Failed to send welcome email: " + e.getMessage());
            throw new RuntimeException("Email send failed", e);
        }
    }
}