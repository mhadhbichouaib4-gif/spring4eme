package com.esprit.reclamation.dto;

import com.esprit.reclamation.enums.CategorieReclamation;
import com.esprit.reclamation.enums.StatutReclamation;

import java.util.Map;

public record ReclamationStatsDTO(
        long total,
        Map<StatutReclamation, Long> parStatut,
        Map<CategorieReclamation, Long> parCategorie
) {}
