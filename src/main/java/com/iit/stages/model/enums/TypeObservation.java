package com.iit.stages.model.enums;

/**
 * Distingue une observation (constat) d'une recommandation (action conseillée).
 */
public enum TypeObservation {
    OBSERVATION("Observation"),
    RECOMMANDATION("Recommandation");

    private final String libelle;

    TypeObservation(String libelle) {
        this.libelle = libelle;
    }

    /** Texte français affiché dans les interfaces. */
    public String getLibelle() {
        return libelle;
    }
}
