package com.esprit.reclamation.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "ecommerce.events";

    // Routing keys publiées par ce service
    public static final String RK_RECLAMATION_CREATED = "reclamation.created";
    public static final String RK_RECLAMATION_STATUS = "reclamation.status.changed";

    // Routing keys consommées depuis panier-commande & livraison
    public static final String RK_ORDER_CANCELLED = "order.cancelled";
    public static final String RK_DELIVERY_STATUS = "delivery.status.changed";

    public static final String Q_ORDER_CANCELLED = "reclamation.order-cancelled";
    public static final String Q_DELIVERY_STATUS = "reclamation.delivery-status";

    @Bean
    public TopicExchange ecommerceExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue orderCancelledQueue() {
        return QueueBuilder.durable(Q_ORDER_CANCELLED).build();
    }

    @Bean
    public Queue deliveryStatusQueue() {
        return QueueBuilder.durable(Q_DELIVERY_STATUS).build();
    }

    @Bean
    public Binding bindOrderCancelled(Queue orderCancelledQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(orderCancelledQueue).to(ecommerceExchange).with(RK_ORDER_CANCELLED);
    }

    @Bean
    public Binding bindDeliveryStatus(Queue deliveryStatusQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(deliveryStatusQueue).to(ecommerceExchange).with(RK_DELIVERY_STATUS);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
