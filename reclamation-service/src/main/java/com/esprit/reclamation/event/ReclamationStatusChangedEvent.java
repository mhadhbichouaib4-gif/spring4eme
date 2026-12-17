package com.esprit.reclamation.event;

import com.esprit.reclamation.enums.StatutReclamation;

public record ReclamationStatusChangedEvent(
        Long reclamationId,
        String reference,
        Long userId,
        Long orderId,
        StatutReclamation ancienStatut,
        StatutReclamation nouveauStatut
) {}
