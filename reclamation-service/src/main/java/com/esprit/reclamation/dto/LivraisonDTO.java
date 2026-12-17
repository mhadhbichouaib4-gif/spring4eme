package com.esprit.reclamation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;

/**
 * DTO représentant une livraison récupérée depuis livraison-service via OpenFeign.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LivraisonDTO(
        Long id,
        Long orderId,
        Long userId,
        String statut,
        String numeroSuivi,
        LocalDate dateEstimee,
        LocalDate dateLivraison
) {}
