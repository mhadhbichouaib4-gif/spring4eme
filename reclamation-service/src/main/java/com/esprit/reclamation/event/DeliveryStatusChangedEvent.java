package com.esprit.reclamation.event;

public record DeliveryStatusChangedEvent(Long orderId, Long userId, String statut) {}
