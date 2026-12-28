package com.iit.stages.dto.mapper;

import com.iit.stages.dto.StageRequestDTO;
import com.iit.stages.dto.StageResponseDTO;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Stage;
import java.util.ArrayList;
import java.util.List;

/**
 * Conversion entre l'entité {@link Stage} et ses DTO.
 */
public final class StageMapper {

    private StageMapper() {
    }

    /** Les relations ne portent que l'identifiant ; le service charge les vraies entités. */
    public static Stage toEntity(StageRequestDTO dto) {
        Stage stage = new Stage();
        stage.setTitre(dto.getTitre());
        stage.setDescription(dto.getDescription());
        stage.setTechnologies(dto.getTechnologies());
        stage.setDateDebut(dto.getDateDebut());
        stage.setDateFin(dto.getDateFin());

        Etudiant etudiant = new Etudiant();
        etudiant.setId(dto.getEtudiantId());
        stage.setEtudiant(etudiant);

        Entreprise entreprise = new Entreprise();
        entreprise.setId(dto.getEntrepriseId());
        stage.setEntreprise(entreprise);

        if (dto.getEnseignantId() != null) {
            Enseignant enseignant = new Enseignant();
            enseignant.setId(dto.getEnseignantId());
            stage.setEnseignant(enseignant);
        }
        return stage;
    }

    /** Pré-remplit le formulaire de modification. */
    public static StageRequestDTO toRequestDTO(Stage stage) {
        StageRequestDTO dto = new StageRequestDTO();
        dto.setTitre(stage.getTitre());
        dto.setDescription(stage.getDescription());
        dto.setTechnologies(stage.getTechnologies());
        dto.setDateDebut(stage.getDateDebut());
        dto.setDateFin(stage.getDateFin());
        dto.setEtudiantId(stage.getEtudiant().getId());
        dto.setEntrepriseId(stage.getEntreprise().getId());
        if (stage.getEnseignant() != null) {
            dto.setEnseignantId(stage.getEnseignant().getId());
        }
        return dto;
    }

    public static StageResponseDTO toDTO(Stage stage) {
        StageResponseDTO dto = new StageResponseDTO();
        dto.setId(stage.getId());
        dto.setTitre(stage.getTitre());
        dto.setDescription(stage.getDescription());
        dto.setTechnologies(stage.getTechnologies());
        dto.setDateDebut(stage.getDateDebut());
        dto.setDateFin(stage.getDateFin());
        dto.setStatut(stage.getStatut());
        dto.setAvancementDeclare(stage.getAvancementDeclare());
        dto.setCommentaireAvancement(stage.getCommentaireAvancement());
        dto.setDateAvancement(stage.getDateAvancement());
        dto.setEtapesValidees(stage.getNombreEtapesValidees());
        dto.setEtapesTotal(stage.getEtapes().size());

        dto.setEtudiantId(stage.getEtudiant().getId());
        dto.setEtudiantNomComplet(stage.getEtudiant().getNomComplet());
        dto.setEtudiantEmail(stage.getEtudiant().getEmail());
        dto.setEtudiantFiliere(stage.getEtudiant().getFiliere());

        dto.setEntrepriseId(stage.getEntreprise().getId());
        dto.setEntrepriseNom(stage.getEntreprise().getNom());
        dto.setEntrepriseVille(stage.getEntreprise().getVille());
        dto.setTuteurEntreprise(stage.getEntreprise().getTuteurEntreprise());

        if (stage.getEnseignant() != null) {
            dto.setEnseignantId(stage.getEnseignant().getId());
            dto.setEnseignantNomComplet(stage.getEnseignant().getNomComplet());
            dto.setEnseignantEmail(stage.getEnseignant().getEmail());
        }
        return dto;
    }

    public static List<StageResponseDTO> toDTOs(List<Stage> stages) {
        List<StageResponseDTO> resultat = new ArrayList<>();
        for (Stage stage : stages) {
            resultat.add(toDTO(stage));
        }
        return resultat;
    }
}
