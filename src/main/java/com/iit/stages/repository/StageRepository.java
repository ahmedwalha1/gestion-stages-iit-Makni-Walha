package com.iit.stages.repository;

import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Accès aux stages. {@code @EntityGraph} charge l'étudiant, l'entreprise et l'enseignant
 * dans la même requête : sans lui, chaque ligne d'une liste déclencherait trois requêtes (N+1).
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    Optional<Stage> findAvecDetailsById(Long id);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    List<Stage> findByEtudiantEmailIgnoreCaseOrderByDateDebutDesc(String email);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    List<Stage> findByEnseignantEmailIgnoreCaseOrderByDateDebutDesc(String email);

    /** Stages ouverts à l'affectation : ceux sans encadrant apparaissent en premier. */
    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    @Query("""
            SELECT s FROM Stage s
            WHERE s.statut <> com.iit.stages.model.enums.StatutStage.TERMINE
            ORDER BY CASE WHEN s.enseignant IS NULL THEN 0 ELSE 1 END, s.dateDebut DESC
            """)
    List<Stage> findAffectables();

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    @Query("""
            SELECT s FROM Stage s
            WHERE (LOWER(s.titre) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(CONCAT(s.etudiant.prenom, ' ', s.etudiant.nom)) LIKE LOWER(CONCAT('%', :motCle, '%'))
                   OR LOWER(s.entreprise.nom) LIKE LOWER(CONCAT('%', :motCle, '%')))
              AND (:statut IS NULL OR s.statut = :statut)
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    Page<Stage> rechercher(@Param("motCle") String motCle,
                           @Param("statut") StatutStage statut,
                           Pageable pageable);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEnseignantId(Long enseignantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    boolean existsByEtudiantIdAndStatutNot(Long etudiantId, StatutStage statut);

    long countByEnseignantIsNull();

    @Query("SELECT COALESCE(AVG(s.avancementDeclare), 0.0) FROM Stage s")
    Double calculerAvancementMoyen();

    @Query("SELECT s.statut, COUNT(s) FROM Stage s GROUP BY s.statut")
    List<Object[]> compterParStatut();

    @Query("SELECT s.entreprise.nom, COUNT(s) FROM Stage s GROUP BY s.entreprise.nom ORDER BY COUNT(s) DESC, s.entreprise.nom")
    List<Object[]> compterParEntreprise();

    @Query("SELECT s.etudiant.filiere, COUNT(s) FROM Stage s GROUP BY s.etudiant.filiere ORDER BY COUNT(s) DESC, s.etudiant.filiere")
    List<Object[]> compterParFiliere();
}
