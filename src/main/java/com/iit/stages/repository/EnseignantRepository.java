package com.iit.stages.repository;

import com.iit.stages.model.Enseignant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Accès aux enseignants encadrants.
 */
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    boolean existsByMatricule(String matricule);

    boolean existsByMatriculeAndIdNot(String matricule, Long id);

    List<Enseignant> findAllByOrderByNomAscPrenomAsc();

    @Query("""
            SELECT e FROM Enseignant e
            WHERE LOWER(CONCAT(e.prenom, ' ', e.nom)) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.matricule) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.specialite) LIKE LOWER(CONCAT('%', :motCle, '%'))
            ORDER BY e.nom, e.prenom
            """)
    Page<Enseignant> rechercher(@Param("motCle") String motCle, Pageable pageable);
}
