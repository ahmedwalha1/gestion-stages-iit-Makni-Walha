package com.iit.stages.model.enums;

/**
 * Statut d'un stage. Il n'est jamais saisi : il est déduit par Stage.actualiserStatut().
 */
public enum StatutStage {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    TERMINE("Terminé");

    private final String libelle;

    StatutStage(String libelle) {
        this.libelle = libelle;
    }

    /** Texte français affiché dans les interfaces. */
    public String getLibelle() {
        return libelle;
    }
}
