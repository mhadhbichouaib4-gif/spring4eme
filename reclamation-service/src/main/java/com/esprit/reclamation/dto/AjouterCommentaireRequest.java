package com.esprit.reclamation.dto;

import com.esprit.reclamation.enums.RoleAuteur;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AjouterCommentaireRequest(
        @NotNull(message = "L'identifiant auteur est obligatoire")
        Long auteurId,

        @NotNull(message = "Le rôle auteur est obligatoire")
        RoleAuteur roleAuteur,

        @NotBlank(message = "Le message est obligatoire")
        @Size(max = 1500, message = "Le message ne doit pas dépasser 1500 caractères")
        String message
) {}
