package com.iit.stages.model;

import com.iit.stages.model.enums.TypeLivrable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Livrable déposé par l'étudiant : une description et/ou un lien vers le document.
 * Aucun fichier n'est stocké sur le serveur.
 */
@Entity
@Table(name = "livrables")
public class Livrable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre du livrable est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    @Column(nullable = false, length = 150)
    private String titre;

    @NotNull(message = "Le type de livrable est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeLivrable type = TypeLivrable.AUTRE;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    @Column(length = 1000)
    private String description;

    @Size(max = 500, message = "Le lien ne doit pas dépasser 500 caractères")
    @Column(name = "url_lien", length = 500)
    private String urlLien;

    @Column(name = "date_depot", nullable = false, updatable = false)
    private LocalDateTime dateDepot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public Livrable() {
    }

    public Livrable(String titre, TypeLivrable type, String description, String urlLien) {
        this.titre = titre;
        this.type = type;
        this.description = description;
        this.urlLien = urlLien;
    }

    @PrePersist
    protected void onCreate() {
        if (dateDepot == null) {
            dateDepot = LocalDateTime.now();
        }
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

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public String toString() {
        return "Livrable{id=" + id + ", titre='" + titre + "', type=" + type + '}';
    }
}
