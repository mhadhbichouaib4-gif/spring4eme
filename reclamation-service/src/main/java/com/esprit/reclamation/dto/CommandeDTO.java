package com.esprit.reclamation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO représentant une commande récupérée depuis panier-commande-service via OpenFeign.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CommandeDTO(
        Long id,
        Long userId,
        double montantTotal,
        double remise,
        String statut,
        LocalDateTime dateCommande,
        AdresseCommandeDTO adresse,
        List<LigneCommandeDTO> lignes
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AdresseCommandeDTO(
            Long id,
            String rue,
            String ville,
            String codePostal,
            String telephone
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LigneCommandeDTO(
            Long id,
            Long produitId,
            int quantite,
            double prixUnitaire,
            double sousTotal
    ) {}
}
