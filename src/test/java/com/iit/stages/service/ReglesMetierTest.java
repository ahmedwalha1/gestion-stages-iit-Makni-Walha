package com.iit.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.iit.stages.JeuDeDonnees;
import com.iit.stages.dto.StatistiquesDTO;
import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.DuplicateResourceException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.model.enums.TypeObservation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * Règles métier appliquées par les services, avec la vraie base H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(JeuDeDonnees.class)
class ReglesMetierTest {

    @Autowired
    private JeuDeDonnees donnees;
    @Autowired
    private IStageService stageService;
    @Autowired
    private ISuiviStageService suiviService;
    @Autowired
    private IEtudiantService etudiantService;
    @Autowired
    private IEnseignantService enseignantService;
    @Autowired
    private IEntrepriseService entrepriseService;
    @Autowired
    private IStatistiqueService statistiqueService;

    @BeforeEach
    void preparer() {
        donnees.reinitialiser();
    }

    // ---------------------------------------------------- Stages et affectation

    @Test
    void creerUnStageGenereCinqEtapesDontLaDerniereEcheanceEstLaFinDuStage() {
        Stage stage = donnees.stage;
        assertEquals(5, stage.getEtapes().size());
        assertEquals(stage.getDateFin(), stage.getEtapes().get(4).getDateEcheance());
        assertEquals(StatutStage.EN_COURS, stage.getStatut());
    }

    @Test
    void unStageSansEncadrantEstEnAttentePuisEnCoursApresAffectation() {
        Stage stage = stageService.creer(donnees.nouveauStage(donnees.karim));
        assertEquals(StatutStage.EN_ATTENTE, stage.getStatut());

        Stage affecte = stageService.affecterEnseignant(stage.getId(), donnees.sami.getId());
        assertEquals(StatutStage.EN_COURS, affecte.getStatut());
        assertEquals(1, stageService.listerParEnseignant(JeuDeDonnees.SAMI).size());
    }

    @Test
    void retirerLEncadrantRemetLeStageEnAttente() {
        Stage donneesModifiees = donnees.nouveauStage(donnees.ines);
        Stage modifie = stageService.modifier(donnees.stage.getId(), donneesModifiees);

        assertNull(modifie.getEnseignant());
        assertEquals(StatutStage.EN_ATTENTE, modifie.getStatut());
    }

    @Test
    void unEtudiantNePeutPasAvoirDeuxStagesNonTermines() {
        assertThrows(BusinessException.class, () -> stageService.creer(donnees.nouveauStage(donnees.ines)));
    }

    @Test
    void laDateDeFinNePeutPasPrecederLeDebut() {
        Stage stage = donnees.nouveauStage(donnees.karim);
        stage.setDateFin(stage.getDateDebut().minusDays(1));
        assertThrows(BusinessException.class, () -> stageService.creer(stage));
    }

    // ---------------------------------------------------- Étapes et avancement

    @Test
    void validerUneEtapeNeModifiePasLAvancementDeclareParLEtudiant() {
        stageService.declarerAvancement(donnees.stage.getId(), JeuDeDonnees.INES, 55, "Module terminé");
        suiviService.evaluerEtape(etape(0).getId(), JeuDeDonnees.LEILA, StatutEtape.VALIDEE, "Bien");

        Stage stage = stageService.consulter(donnees.stage.getId(), JeuDeDonnees.INES);
        assertEquals(55, stage.getAvancementDeclare());
        assertEquals(1, stage.getNombreEtapesValidees());
    }

    @Test
    void leStageEstTermineQuandToutesLesEtapesSontValideesEtRepartSiUneEtapeEstARevoir() {
        for (int i = 0; i < 5; i++) {
            suiviService.evaluerEtape(etape(i).getId(), JeuDeDonnees.LEILA, StatutEtape.VALIDEE, null);
        }
        assertEquals(StatutStage.TERMINE, relire().getStatut());
        assertThrows(BusinessException.class,
                () -> stageService.affecterEnseignant(donnees.stage.getId(), donnees.sami.getId()));

        suiviService.evaluerEtape(etape(4).getId(), JeuDeDonnees.LEILA, StatutEtape.A_REVOIR, "À compléter");
        assertEquals(StatutStage.EN_COURS, relire().getStatut());
        assertNull(etape(4).getDateValidation());
    }

    @Test
    void uneEtapeNePeutPasEtreRemiseAFaire() {
        assertThrows(BusinessException.class,
                () -> suiviService.evaluerEtape(etape(0).getId(), JeuDeDonnees.LEILA, StatutEtape.A_FAIRE, null));
    }

    @Test
    void lAvancementResteEntreZeroEtCent() {
        assertThrows(BusinessException.class,
                () -> stageService.declarerAvancement(donnees.stage.getId(), JeuDeDonnees.INES, 101, null));
    }

    // ---------------------------------------------------- Réunions

    @Test
    void uneReunionPlanifieeDoitEtreAVenirMaisUneReunionPasseePeutEtreEnregistree() {
        LocalDateTime hier = LocalDateTime.now().minusDays(1);
        ReunionSuivi planifiee = new ReunionSuivi(hier, "Point", null, null);
        assertThrows(BusinessException.class,
                () -> suiviService.planifierReunion(donnees.stage.getId(), JeuDeDonnees.LEILA, planifiee));

        ReunionSuivi realisee = new ReunionSuivi(hier, "Point", null, "Compte-rendu");
        realisee.setStatut(StatutReunion.REALISEE);
        suiviService.planifierReunion(donnees.stage.getId(), JeuDeDonnees.LEILA, realisee);
        assertEquals(1, suiviService.listerReunions(donnees.stage.getId(), JeuDeDonnees.INES).size());
        assertTrue(suiviService.listerProchainesReunions(JeuDeDonnees.LEILA).isEmpty());
    }

    @Test
    void uneReunionAnnuleeNeRedevientPasPlanifiee() {
        ReunionSuivi reunion = suiviService.planifierReunion(donnees.stage.getId(), JeuDeDonnees.LEILA,
                new ReunionSuivi(LocalDateTime.now().plusDays(3), "Point", null, null));
        reunion.setStatut(StatutReunion.ANNULEE);
        suiviService.modifierReunion(reunion.getId(), JeuDeDonnees.LEILA, reunion);

        ReunionSuivi retour = new ReunionSuivi(reunion.getDateReunion(), "Point", null, null);
        assertThrows(BusinessException.class,
                () -> suiviService.modifierReunion(reunion.getId(), JeuDeDonnees.LEILA, retour));
    }

    // ---------------------------------------------------- Droits d'accès

    @Test
    void seulLEncadrantDuStageAgitSurLeSuivi() {
        Long stageId = donnees.stage.getId();
        Long etapeId = etape(0).getId();
        Observation observation = suiviService.ajouterObservation(stageId, JeuDeDonnees.LEILA,
                new Observation(TypeObservation.RECOMMANDATION, "Tester"));
        ReunionSuivi reunion = suiviService.planifierReunion(stageId, JeuDeDonnees.LEILA,
                new ReunionSuivi(LocalDateTime.now().plusDays(1), "Point", null, null));

        for (String intrus : new String[]{JeuDeDonnees.SAMI, JeuDeDonnees.INES}) {
            refuse(() -> suiviService.evaluerEtape(etapeId, intrus, StatutEtape.VALIDEE, null));
            refuse(() -> suiviService.ajouterObservation(stageId, intrus,
                    new Observation(TypeObservation.OBSERVATION, "x")));
            refuse(() -> suiviService.supprimerObservation(observation.getId(), intrus));
            refuse(() -> suiviService.trouverReunion(reunion.getId(), intrus));
            refuse(() -> suiviService.supprimerReunion(reunion.getId(), intrus));
        }
    }

    @Test
    void unEtudiantNeVoitEtNeModifieQueSonStage() {
        Long stageId = donnees.stage.getId();
        Livrable livrable = suiviService.deposerLivrable(stageId, JeuDeDonnees.INES,
                new Livrable("Code", TypeLivrable.CODE_SOURCE, null, "https://example.org"));

        refuse(() -> stageService.consulter(stageId, JeuDeDonnees.KARIM));
        refuse(() -> suiviService.listerObservations(stageId, JeuDeDonnees.KARIM));
        refuse(() -> suiviService.listerLivrables(stageId, JeuDeDonnees.KARIM));
        refuse(() -> stageService.declarerAvancement(stageId, JeuDeDonnees.KARIM, 10, null));
        refuse(() -> suiviService.supprimerLivrable(livrable.getId(), JeuDeDonnees.KARIM));
        assertThrows(ResourceNotFoundException.class, () -> stageService.trouverStageEtudiant(JeuDeDonnees.KARIM));
    }

    // ---------------------------------------------------- Livrables

    @Test
    void unLivrableDemandeAuMoinsUnLienOuUneDescription() {
        assertThrows(BusinessException.class, () -> suiviService.deposerLivrable(donnees.stage.getId(),
                JeuDeDonnees.INES, new Livrable("Rapport", TypeLivrable.RAPPORT_FINAL, " ", null)));
    }

    // ---------------------------------------------------- Comptes et entreprises

    @Test
    void leMotDePasseEstChiffreEtConserveSiLeChampResteVide() {
        assertNotEquals(JeuDeDonnees.MOT_DE_PASSE, donnees.ines.getMotDePasse());

        Etudiant modification = new Etudiant("Ben Salah", "Inès", JeuDeDonnees.INES, null,
                null, "ETU-1", "Génie logiciel", null, null);
        Etudiant modifie = etudiantService.modifier(donnees.ines.getId(), modification);
        assertEquals("Inès", modifie.getPrenom());
        assertEquals(donnees.ines.getMotDePasse(), modifie.getMotDePasse());
    }

    @Test
    void lesDoublonsSontRefuses() {
        assertThrows(DuplicateResourceException.class, () -> etudiantService.creer(new Etudiant("A", "B",
                JeuDeDonnees.LEILA, "Secret123!", null, "ETU-9", "X", null, null)));
    }

    @Test
    void onNeSupprimePasUnePersonneOuUneEntrepriseLieeAUnStage() {
        assertThrows(BusinessException.class, () -> etudiantService.supprimer(donnees.ines.getId()));
        assertThrows(BusinessException.class, () -> enseignantService.supprimer(donnees.leila.getId()));
        assertThrows(BusinessException.class, () -> entrepriseService.supprimer(donnees.medina.getId()));
        etudiantService.supprimer(donnees.karim.getId());
        assertThrows(ResourceNotFoundException.class, () -> etudiantService.trouverParId(donnees.karim.getId()));
    }

    // ---------------------------------------------------- Statistiques

    @Test
    void lesStatistiquesRefletentLesDonnees() {
        stageService.creer(donnees.nouveauStage(donnees.karim));
        stageService.declarerAvancement(donnees.stage.getId(), JeuDeDonnees.INES, 50, null);
        suiviService.evaluerEtape(etape(0).getId(), JeuDeDonnees.LEILA, StatutEtape.VALIDEE, null);

        StatistiquesDTO stats = statistiqueService.calculer();
        assertEquals(2, stats.getTotalStages());
        assertEquals(1, stats.getStagesSansEncadrant());
        assertEquals(25, stats.getAvancementMoyen());
        assertEquals(1, stats.getEtapesValidees());
        assertEquals(10, stats.getEtapesTotal());
        assertEquals(1L, stats.getStagesParStatut().get("En attente"));
        assertEquals(0L, stats.getStagesParStatut().get("Terminé"));
        assertEquals(2L, stats.getStagesParEntreprise().get("Medina Soft"));
    }

    private Stage relire() {
        return stageService.consulter(donnees.stage.getId(), JeuDeDonnees.ADMIN);
    }

    private EtapeProgression etape(int index) {
        return relire().getEtapes().get(index);
    }

    private void refuse(org.junit.jupiter.api.function.Executable action) {
        assertThrows(UnauthorizedActionException.class, action);
    }
}
