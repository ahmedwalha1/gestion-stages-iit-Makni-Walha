package com.iit.stages.repository;

import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.enums.StatutReunion;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux réunions de suivi (l'étudiant est chargé avec la réunion pour l'affichage).
 */
public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {

    @EntityGraph(attributePaths = {"stage", "stage.etudiant"})
    List<ReunionSuivi> findByStageIdOrderByDateReunionDesc(Long stageId);

    @EntityGraph(attributePaths = {"stage", "stage.etudiant"})
    List<ReunionSuivi> findByStageEnseignantEmailIgnoreCaseOrderByDateReunionDesc(String email);

    @EntityGraph(attributePaths = {"stage", "stage.etudiant"})
    List<ReunionSuivi> findByStageEnseignantEmailIgnoreCaseAndStatutAndDateReunionAfterOrderByDateReunionAsc(
            String email, StatutReunion statut, LocalDateTime date);
}
