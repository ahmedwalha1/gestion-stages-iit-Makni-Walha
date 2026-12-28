package com.iit.stages.repository;

import com.iit.stages.model.Observation;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux observations et recommandations (l'auteur est chargé pour l'affichage).
 */
public interface ObservationRepository extends JpaRepository<Observation, Long> {

    @EntityGraph(attributePaths = "auteur")
    List<Observation> findByStageIdOrderByDateCreationDescIdDesc(Long stageId);
}
