package com.iit.stages.dto;

import com.iit.stages.model.enums.TypeLivrable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Livrable échangé avec l'API et le formulaire de l'étudiant.
 * Le lien n'accepte que http(s) : un lien « javascript: » serait exécuté au clic de l'enseignant.
 */
public class LivrableDTO {

    private Long id;

    @NotBlank(message = "Le titre du livrable est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    private String titre;

    @NotNull(message = "Le type de livrable est obligatoire")
    private TypeLivrable type = TypeLivrable.AUTRE;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    @Size(max = 500, message = "Le lien ne doit pas dépasser 500 caractères")
    @Pattern(regexp = "^https?://\\S+$", message = "Le lien doit commencer par http:// ou https://")
    private String urlLien;

    private LocalDateTime dateDepot;

    private Long stageId;

    public LivrableDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public TypeLivrable getType() {
        return type;
    }

    public void setType(TypeLivrable type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrlLien() {
        return urlLien;
    }

    public void setUrlLien(String urlLien) {
        this.urlLien = urlLien;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDateTime dateDepot) {
        this.dateDepot = dateDepot;
    }

    public Long getStageId() {
        return stageId;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }
}
