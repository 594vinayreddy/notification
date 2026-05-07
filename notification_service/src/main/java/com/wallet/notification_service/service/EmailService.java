// service/EmailService.java
package com.wallet.notification_service.service;

import com.postmarkapp.postmark.client.ApiClient;
import com.postmarkapp.postmark.client.data.model.message.Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class EmailService {

    private final ApiClient postmarkClient;

    @Value("${postmark.from-email}")
    private String fromEmail;

    public EmailService(ApiClient postmarkClient) {
        this.postmarkClient = postmarkClient;
    }

    public void sendWelcomeEmail(String toEmail, String fullName) throws Exception {
        Message message = new Message(
                fromEmail,
                toEmail,
                "Welcome to E-wallet, " + fullName + "!",
                "Hi " + fullName + ", welcome! Your account is ready."
        );
        message.setHtmlBody(
                "<h2>Welcome, " + fullName + "!</h2>" +
                        "<p>Your account has been created successfully.</p>"
        );
        postmarkClient.deliverMessage(message);
        System.out.println("Welcome email sent to: " + toEmail);
    }

    public void sendMoneySentEmail(String toEmail, String fullName,
                                   BigDecimal amount) throws Exception {
        String subject = "You sent " + amount;
        String body = "Hi " + fullName + ", you successfully sent " +" "+ amount + ". Transaction ID: ";
        Message message = new Message(fromEmail, toEmail, subject, body);
        message.setHtmlBody(
                "<h2>Money Sent ✅</h2>" +
                        "<p>Hi <strong>" + fullName + "</strong>,</p>" +
                        "<p>You sent <strong>"  + " " + amount + "</strong>.</p>" +
                        "<p>Transaction ID: <code>"  + "</code></p>"
        );
        postmarkClient.deliverMessage(message);
    }

    public void sendMoneyReceivedEmail(String toEmail, String fullName,
                                       BigDecimal amount) throws Exception {
        String subject = "You received "  + " " + amount;
        String body = "Hi " + fullName + ", you received " +
                 " " + amount + ". Transaction ID: ";
        Message message = new Message(fromEmail, toEmail, subject, body);
        message.setHtmlBody(
                "<h2>Money Received 💰</h2>" +
                        "<p>Hi <strong>" + fullName + "</strong>,</p>" +
                        "<p>You received <strong>"  + " " + amount + "</strong>.</p>" +
                        "<p>Transaction ID: <code>"  + "</code></p>"
        );
        postmarkClient.deliverMessage(message);
    }

}