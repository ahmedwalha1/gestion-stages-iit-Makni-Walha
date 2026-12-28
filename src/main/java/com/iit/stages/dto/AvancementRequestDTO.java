package com.iit.stages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de requête pour la déclaration d'avancement d'un stage par l'étudiant.
 */
public class AvancementRequestDTO {

    @NotNull(message = "Indiquez un pourcentage")
    @Min(value = 0, message = "L'avancement ne peut pas être négatif")
    @Max(value = 100, message = "L'avancement ne peut pas dépasser 100 %")
    private Integer pourcentage;

    @Size(max = 1500, message = "Le commentaire d'avancement ne doit pas dépasser 1500 caractères")
    private String commentaire;

    public Integer getPourcentage() {
        return pourcentage;
    }

    public void setPourcentage(Integer pourcentage) {
        this.pourcentage = pourcentage;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
