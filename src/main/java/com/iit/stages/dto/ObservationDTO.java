package com.iit.stages.dto;

import com.iit.stages.model.enums.TypeObservation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Observation ou recommandation échangée avec l'API et le formulaire de l'enseignant.
 */
public class ObservationDTO {

    private Long id;

    @NotNull(message = "Choisissez observation ou recommandation")
    private TypeObservation type = TypeObservation.OBSERVATION;

    @NotBlank(message = "Le contenu est obligatoire")
    @Size(max = 2000, message = "Le contenu ne doit pas dépasser 2000 caractères")
    private String contenu;

    private LocalDateTime dateCreation;

    private Long stageId;

    private String auteurNomComplet;

    public ObservationDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TypeObservation getType() {
        return type;
    }

    public void setType(TypeObservation type) {
        this.type = type;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }

    public String getAuteurNomComplet() {
        return auteurNomComplet;
    }

    public void setAuteurNomComplet(String auteurNomComplet) {
        this.auteurNomComplet = auteurNomComplet;
    }
}
