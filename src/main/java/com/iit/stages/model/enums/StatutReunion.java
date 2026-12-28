package com.iit.stages.model.enums;

/**
 * Statut d'une réunion de suivi.
 */
public enum StatutReunion {
    PLANIFIEE("Planifiée"),
    REALISEE("Réalisée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutReunion(String libelle) {
        this.libelle = libelle;
    }

    /** Texte français affiché dans les interfaces. */
    public String getLibelle() {
        return libelle;
    }
}
