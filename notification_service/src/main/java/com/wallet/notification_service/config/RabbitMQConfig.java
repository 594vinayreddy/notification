package com.wallet.notification_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "ewallet.exchange";

    // notification-service consumes transaction events (sent/received) from wallet-service
    public static final String NOTIFICATION_TRANSACTION_QUEUE = "notification.transaction.queue";
    // notification-service consumes registration events from auth-service
    public static final String NOTIFICATION_REGISTERED_QUEUE  = "notification.registered.queue";

    // Routing keys — must match exactly what wallet-service and auth-service publish with
    public static final String ROUTING_KEY_MONEY_SENT      = "wallet.money.sent";
    public static final String ROUTING_KEY_MONEY_RECEIVED  = "wallet.money.received";
    public static final String ROUTING_KEY_USER_REGISTERED = "notification.registered";

    @Bean
    public DirectExchange ewalletExchange() {
        return new DirectExchange(EXCHANGE);
    }

    // --- Queues ---

    // Receives wallet.money.sent and wallet.money.received events from wallet-service
    @Bean
    public Queue notificationTransactionQueue() {
        return QueueBuilder.durable(NOTIFICATION_TRANSACTION_QUEUE).build();
    }

    // Receives notification.registered events from auth-service on user registration
    @Bean
    public Queue notificationRegisteredQueue() {
        return QueueBuilder.durable(NOTIFICATION_REGISTERED_QUEUE).build();
    }

    // --- Bindings ---

    // wallet.money.sent → notification.transaction.queue
    @Bean
    public Binding moneySentBinding(Queue notificationTransactionQueue, DirectExchange ewalletExchange) {
        return BindingBuilder
                .bind(notificationTransactionQueue)
                .to(ewalletExchange)
                .with(ROUTING_KEY_MONEY_SENT);
    }

    // wallet.money.received → notification.transaction.queue
    @Bean
    public Binding moneyReceivedBinding(Queue notificationTransactionQueue, DirectExchange ewalletExchange) {
        return BindingBuilder
                .bind(notificationTransactionQueue)
                .to(ewalletExchange)
                .with(ROUTING_KEY_MONEY_RECEIVED);
    }

    // notification.registered → notification.registered.queue
    @Bean
    public Binding userRegisteredBinding(Queue notificationRegisteredQueue, DirectExchange ewalletExchange) {
        return BindingBuilder
                .bind(notificationRegisteredQueue)
                .to(ewalletExchange)
                .with(ROUTING_KEY_USER_REGISTERED);
    }

    // --- Messaging Infrastructure ---

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    // Needed to consume from both notification queues
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }
}