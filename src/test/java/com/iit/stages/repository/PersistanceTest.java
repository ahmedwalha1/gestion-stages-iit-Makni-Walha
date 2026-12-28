package com.iit.stages.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.Role;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.model.enums.TypeObservation;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Tests de persistance : héritage, relations, cascades, contraintes et requêtes JPQL.
 */
@DataJpaTest
@ActiveProfiles("test")
class PersistanceTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private LivrableRepository livrableRepository;
    @Autowired
    private ObservationRepository observationRepository;
    @Autowired
    private EtapeProgressionRepository etapeRepository;

    private Etudiant ines;
    private Enseignant leila;
    private Entreprise medina;
    private Stage stage;

    @BeforeEach
    void preparer() {
        Role role = entityManager.persist(new Role("ROLE_ETUDIANT", "Étudiant"));
        ines = new Etudiant("Ben Salah", "Ines", "ines@test.demo", "hash", null, "ETU-1", "Génie logiciel", null, null);
        ines.ajouterRole(role);
        entityManager.persist(ines);
        leila = entityManager.persist(
                new Enseignant("Kammoun", "Leila", "leila@test.demo", "hash", null, "ENS-1", null, null));
        medina = entityManager.persist(new Entreprise("Medina Soft", null, null, "Sfax", null, null, null));

        stage = new Stage("Réservation", null, null, LocalDate.now(), LocalDate.now().plusDays(30), ines, medina);
        stage.setEnseignant(leila);
        stage.ajouterEtape(new EtapeProgression(2, "Conception", null, null));
        stage.ajouterEtape(new EtapeProgression(1, "Cahier des charges", null, null));
        stage.actualiserStatut();
        entityManager.persist(stage);
        vider();
    }

    @Test
    void heritageJoinedRenvoieLaSousClasseEtSesRoles() {
        var utilisateur = utilisateurRepository.findByEmailIgnoreCase("INES@test.demo").orElseThrow();

        Etudiant etudiant = assertInstanceOf(Etudiant.class, utilisateur);
        assertEquals("Génie logiciel", etudiant.getFiliere());
        assertEquals("ROLE_ETUDIANT", etudiant.getRoles().iterator().next().getRole());
    }

    @Test
    void stageConserveSesRelationsEtLOrdreDesEtapes() {
        Stage relu = stageRepository.findAvecDetailsById(stage.getId()).orElseThrow();

        assertEquals("Ines Ben Salah", relu.getEtudiant().getNomComplet());
        assertEquals("Leila Kammoun", relu.getEnseignant().getNomComplet());
        assertEquals("Medina Soft", relu.getEntreprise().getNom());
        assertEquals("Cahier des charges", relu.getEtapes().get(0).getTitre());
        assertEquals("Conception", relu.getEtapes().get(1).getTitre());
    }

    @Test
    void supprimerUnStageSupprimeSonSuiviMaisPasLesPersonnes() {
        Livrable livrable = new Livrable("Rapport", TypeLivrable.RAPPORT_FINAL, "v1", null);
        livrable.setStage(stage);
        entityManager.persist(livrable);
        Observation observation = new Observation(TypeObservation.RECOMMANDATION, "Ajouter des tests");
        observation.setStage(stage);
        observation.setAuteur(leila);
        entityManager.persist(observation);
        vider();

        stageRepository.delete(stageRepository.findById(stage.getId()).orElseThrow());
        vider();

        assertEquals(0, stageRepository.count());
        assertEquals(0, etapeRepository.count());
        assertEquals(0, livrableRepository.count());
        assertEquals(0, observationRepository.count());
        assertEquals(2, utilisateurRepository.count());
    }

    @Test
    void emailEtNumeroDeCarteSontUniques() {
        Etudiant doublon = new Etudiant("Autre", "Nom", "ines@test.demo", "hash", null, "ETU-9", "Réseaux", null, null);
        assertThrows(DataIntegrityViolationException.class, () -> etudiantRepository.saveAndFlush(doublon));
    }

    @Test
    void rechercheDesStagesParEtudiantEntrepriseEtStatut() {
        PageRequest page = PageRequest.of(0, 10);

        assertEquals(1, stageRepository.rechercher("ines ben", null, page).getTotalElements());
        assertEquals(1, stageRepository.rechercher("MEDINA", StatutStage.EN_COURS, page).getTotalElements());
        assertEquals(1, stageRepository.rechercher("", null, page).getTotalElements());
        assertEquals(0, stageRepository.rechercher("", StatutStage.TERMINE, page).getTotalElements());
        assertEquals(0, stageRepository.rechercher("introuvable", null, page).getTotalElements());
    }

    @Test
    void rechercheAccepteLesColonnesFacultativesVides() {
        assertEquals(1, etudiantRepository.rechercher("génie", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, etudiantRepository.rechercher("", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void stagesSansEncadrantApparaissentEnPremierPourLAffectation() {
        Etudiant karim = entityManager.persist(
                new Etudiant("Jaziri", "Karim", "karim@test.demo", "hash", null, "ETU-2", "Réseaux", null, null));
        Stage ancien = new Stage("Sans encadrant", null, null,
                LocalDate.now().minusYears(1), LocalDate.now(), karim, medina);
        entityManager.persist(ancien);
        vider();

        List<Stage> stages = stageRepository.findAffectables();

        assertEquals(2, stages.size());
        assertEquals("Sans encadrant", stages.get(0).getTitre());
    }

    @Test
    void statistiquesCalculeesParLaBase() {
        assertEquals(0.0, stageRepository.calculerAvancementMoyen());
        assertEquals(StatutStage.EN_COURS, stageRepository.compterParStatut().get(0)[0]);
        assertEquals("Medina Soft", stageRepository.compterParEntreprise().get(0)[0]);
        assertEquals(1L, stageRepository.compterParFiliere().get(0)[1]);
        assertTrue(stageRepository.existsByEtudiantIdAndStatutNot(ines.getId(), StatutStage.TERMINE));
    }

    private void vider() {
        entityManager.flush();
        entityManager.clear();
    }
}
