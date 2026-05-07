// listener/NotificationListener.java
package com.wallet.notification_service.listner;

import com.wallet.notification_service.config.RabbitMQConfig;
import com.wallet.notification_service.event.UserRegisteredEvent;
import com.wallet.notification_service.event.WalletTransactionEvent;
import com.wallet.notification_service.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    private final EmailService emailService;

    public NotificationListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleUserRegistered(UserRegisteredEvent event) {
        System.out.println("Received user.registered event for: " + event.getEmail());
        try {
            emailService.sendWelcomeEmail(event.getEmail(), event.getFullName());
        } catch (Exception e) {
            System.err.println("Failed to send welcome email: " + e.getMessage());
            // In production: throw exception so RabbitMQ retries
            throw new RuntimeException("Email send failed", e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.WALLET_QUEUE)
    public void handleWalletTransaction(WalletTransactionEvent event) {
        System.out.println("Received wallet event: " + event.getType() + " for " + event.getEmail());
        try {
            if ("SENT".equals(event.getType())) {
                emailService.sendMoneySentEmail(
                        event.getEmail(), event.getFullName(),
                        event.getAmount()
                );
            } else if ("RECEIVED".equals(event.getType())) {
                emailService.sendMoneyReceivedEmail(
                        event.getEmail(), event.getFullName(),
                        event.getAmount()
                );
            }
        } catch (Exception e) {
            System.err.println("Failed to send wallet email: " + e.getMessage());
            throw new RuntimeException("Email send failed", e);
        }
    }
}