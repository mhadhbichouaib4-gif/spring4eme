package com.esprit.reclamation.messaging;

import com.esprit.reclamation.config.RabbitConfig;
import com.esprit.reclamation.event.ReclamationCreatedEvent;
import com.esprit.reclamation.event.ReclamationStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReclamationEventPublisher {

    private final RabbitTemplate rabbit;

    public void reclamationCreated(ReclamationCreatedEvent event) {
        sendSafe(RabbitConfig.RK_RECLAMATION_CREATED, event);
    }

    public void reclamationStatusChanged(ReclamationStatusChangedEvent event) {
        sendSafe(RabbitConfig.RK_RECLAMATION_STATUS, event);
    }

    private void sendSafe(String routingKey, Object payload) {
        try {
            rabbit.convertAndSend(RabbitConfig.EXCHANGE, routingKey, payload);
        } catch (AmqpException ex) {
            log.warn("Impossible de publier l'événement {} sur RabbitMQ : {}", routingKey, ex.getMessage());
        }
    }
}
