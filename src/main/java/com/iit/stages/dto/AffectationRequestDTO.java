package com.iit.stages.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO de requête pour l'affectation d'un enseignant encadrant à un stage.
 */
public class AffectationRequestDTO {

    @NotNull(message = "Sélectionnez un enseignant")
    private Long enseignantId;

    public AffectationRequestDTO() {
    }

    public AffectationRequestDTO(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }
}
