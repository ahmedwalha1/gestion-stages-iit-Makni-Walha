package com.iit.stages.repository;

import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.enums.StatutEtape;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux étapes de progression.
 */
public interface EtapeProgressionRepository extends JpaRepository<EtapeProgression, Long> {

    List<EtapeProgression> findByStageIdOrderByOrdreAsc(Long stageId);

    long countByStatut(StatutEtape statut);
}
