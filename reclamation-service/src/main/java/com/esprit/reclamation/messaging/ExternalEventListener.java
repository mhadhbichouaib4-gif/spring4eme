package com.esprit.reclamation.messaging;

import com.esprit.reclamation.config.RabbitConfig;
import com.esprit.reclamation.event.DeliveryStatusChangedEvent;
import com.esprit.reclamation.event.OrderCancelledEvent;
import com.esprit.reclamation.service.ReclamationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalEventListener {

    private final ReclamationService service;

    @RabbitListener(queues = RabbitConfig.Q_ORDER_CANCELLED)
    public void onOrderCancelled(OrderCancelledEvent event) {
        if (event != null && event.orderId() != null) {
            log.info("Événement order.cancelled reçu pour la commande {}", event.orderId());
            service.onOrderCancelled(event.orderId());
        }
    }

    @RabbitListener(queues = RabbitConfig.Q_DELIVERY_STATUS)
    public void onDeliveryStatusChanged(DeliveryStatusChangedEvent event) {
        if (event != null && event.orderId() != null) {
            log.info("Événement delivery.status.changed reçu pour commande {} : {}", event.orderId(), event.statut());
            service.onDeliveryStatusChanged(event.orderId(), event.statut());
        }
    }
}
