package com.wallet.notification_service.listner;

import com.wallet.notification_service.config.RabbitMQConfig;
import com.wallet.notification_service.event.WalletTransactionEvent;
import com.wallet.notification_service.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class WalletTransactionListener {

    private final EmailService emailService;

    public WalletTransactionListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_TRANSACTION_QUEUE)
    public void handleMoneySent(WalletTransactionEvent event) {
        System.out.println("Received wallet.money.sent event for: " + event.getEmail());
        try {
            emailService.sendMoneySentEmail(
                    event.getEmail(),
                    event.getFullName(),
                    event.getAmount()
            );
        } catch (Exception e) {
            System.err.println("Failed to send money-sent email: " + e.getMessage());
            throw new RuntimeException("Email send failed", e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_TRANSACTION_QUEUE)
    public void handleMoneyReceived(WalletTransactionEvent event) {
        System.out.println("Received wallet.money.received event for: " + event.getEmail());
        try {
            emailService.sendMoneyReceivedEmail(
                    event.getEmail(),
                    event.getFullName(),
                    event.getAmount()
            );
        } catch (Exception e) {
            System.err.println("Failed to send money-received email: " + e.getMessage());
            throw new RuntimeException("Email send failed", e);
        }
    }
}