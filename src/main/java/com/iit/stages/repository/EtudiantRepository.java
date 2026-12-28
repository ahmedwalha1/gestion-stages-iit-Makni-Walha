package com.iit.stages.repository;

import com.iit.stages.model.Etudiant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Accès aux étudiants.
 */
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByNumeroCarte(String numeroCarte);

    boolean existsByNumeroCarteAndIdNot(String numeroCarte, Long id);

    List<Etudiant> findAllByOrderByNomAscPrenomAsc();

    @Query("""
            SELECT e FROM Etudiant e
            WHERE LOWER(CONCAT(e.prenom, ' ', e.nom)) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.numeroCarte) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.filiere) LIKE LOWER(CONCAT('%', :motCle, '%'))
            ORDER BY e.nom, e.prenom
            """)
    Page<Etudiant> rechercher(@Param("motCle") String motCle, Pageable pageable);
}
