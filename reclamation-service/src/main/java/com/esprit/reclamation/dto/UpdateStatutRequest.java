package com.esprit.reclamation.dto;

import com.esprit.reclamation.enums.StatutReclamation;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateStatutRequest(
        @NotNull(message = "Le nouveau statut est obligatoire")
        StatutReclamation statut,

        @Size(max = 500, message = "Le commentaire ne doit pas dépasser 500 caractères")
        String commentaire,

        @Size(max = 1500, message = "La réponse admin ne doit pas dépasser 1500 caractères")
        String reponseAdmin
) {}
