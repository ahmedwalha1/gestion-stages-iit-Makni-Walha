package com.iit.stages.model.enums;

/**
 * Statut d'une étape de progression, décidé par l'enseignant encadrant.
 */
public enum StatutEtape {
    A_FAIRE("À faire"),
    VALIDEE("Validée"),
    A_REVOIR("À revoir");

    private final String libelle;

    StatutEtape(String libelle) {
        this.libelle = libelle;
    }

    /** Texte français affiché dans les interfaces. */
    public String getLibelle() {
        return libelle;
    }
}
