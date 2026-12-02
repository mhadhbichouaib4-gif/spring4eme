package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;

final class ServiceValidation {

    private ServiceValidation() {
    }

    static void requireNullId(Long id, String entityName) {
        if (id != null) {
            throw new IllegalArgumentException(
                    "Un(e) nouveau/nouvelle " + entityName + " ne doit pas avoir d'identifiant");
        }
    }

    static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' est obligatoire");
        }
    }

    static void requireNonNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' est obligatoire");
        }
    }

    static void requireNonNegative(BigDecimal value, String fieldName) {
        if (value != null && value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le champ '" + fieldName + "' ne peut pas être négatif");
        }
    }

    static void requireValidDateRange(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être antérieure à la date de début");
        }
    }
}
