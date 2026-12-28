package com.iit.stages.repository;

import com.iit.stages.model.Livrable;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux livrables.
 */
public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageIdOrderByDateDepotDescIdDesc(Long stageId);
}
