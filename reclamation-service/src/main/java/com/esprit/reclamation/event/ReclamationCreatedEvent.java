package com.esprit.reclamation.event;

import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;

public record ReclamationCreatedEvent(
        Long reclamationId,
        String reference,
        Long userId,
        Long orderId,
        CategorieReclamation categorie,
        PrioriteReclamation priorite
) {}
