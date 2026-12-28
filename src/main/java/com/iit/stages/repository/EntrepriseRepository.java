package com.iit.stages.repository;

import com.iit.stages.model.Entreprise;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Accès aux entreprises d'accueil.
 */
public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);

    List<Entreprise> findAllByOrderByNomAsc();

    @Query("""
            SELECT e FROM Entreprise e
            WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.secteur) LIKE LOWER(CONCAT('%', :motCle, '%'))
               OR LOWER(e.ville) LIKE LOWER(CONCAT('%', :motCle, '%'))
            ORDER BY e.nom
            """)
    Page<Entreprise> rechercher(@Param("motCle") String motCle, Pageable pageable);
}
