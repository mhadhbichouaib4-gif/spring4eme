package com.esprit.reclamation.dto;

import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.PrioriteReclamation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReclamationRequest(
        @NotNull(message = "L'identifiant utilisateur est obligatoire")
        Long userId,

        Long orderId,

        Long livraisonId,

        String produitId,

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String titre,

        @NotBlank(message = "La description est obligatoire")
        @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
        String description,

        @NotNull(message = "La catégorie est obligatoire")
        CategorieReclamation categorie,

        PrioriteReclamation priorite,

        String pieceJointeUrl
) {}
