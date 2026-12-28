package com.iit.stages.model.enums;

/**
 * Nature d'un livrable déposé par l'étudiant.
 */
public enum TypeLivrable {
    CAHIER_DES_CHARGES("Cahier des charges"),
    RAPPORT_INTERMEDIAIRE("Rapport intermédiaire"),
    RAPPORT_FINAL("Rapport final"),
    CODE_SOURCE("Code source"),
    PRESENTATION("Présentation"),
    AUTRE("Autre");

    private final String libelle;

    TypeLivrable(String libelle) {
        this.libelle = libelle;
    }

    /** Texte français affiché dans les interfaces. */
    public String getLibelle() {
        return libelle;
    }
}
