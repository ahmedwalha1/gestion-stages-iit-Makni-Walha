package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.repository.EtapeProgressionRepository;
import com.iit.stages.repository.LivrableRepository;
import com.iit.stages.repository.ObservationRepository;
import com.iit.stages.repository.ReunionSuiviRepository;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SuiviStageServiceImpl implements ISuiviStageService {

    private final IStageService stageService;
    private final EtapeProgressionRepository etapeRepository;
    private final ReunionSuiviRepository reunionRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;

    public SuiviStageServiceImpl(IStageService stageService,
                                 EtapeProgressionRepository etapeRepository,
                                 ReunionSuiviRepository reunionRepository,
                                 ObservationRepository observationRepository,
                                 LivrableRepository livrableRepository) {
        this.stageService = stageService;
        this.etapeRepository = etapeRepository;
        this.reunionRepository = reunionRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
    }

    // ------------------------------------------------------------ Étapes de progression

    @Override
    @Transactional(readOnly = true)
    public List<EtapeProgression> listerEtapes(Long stageId, String emailUtilisateur) {
        return stageService.consulter(stageId, emailUtilisateur).getEtapes();
    }

    @Override
    public EtapeProgression evaluerEtape(Long etapeId, String emailEnseignant,
                                         StatutEtape decision, String commentaire) {
        if (decision != StatutEtape.VALIDEE && decision != StatutEtape.A_REVOIR) {
            throw new BusinessException("La décision doit être « Validée » ou « À revoir »");
        }
        EtapeProgression etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Étape", etapeId));
        verifierEncadrant(etape.getStage(), emailEnseignant);

        etape.setStatut(decision);
        etape.setCommentaireValidation(commentaire);
        etape.setDateValidation(decision == StatutEtape.VALIDEE ? LocalDateTime.now() : null);
        etape.getStage().actualiserStatut();
        return etape;
    }

    // ------------------------------------------------------------ Réunions de suivi

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerReunions(Long stageId, String emailUtilisateur) {
        stageService.consulter(stageId, emailUtilisateur);
        return reunionRepository.findByStageIdOrderByDateReunionDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerReunionsEnseignant(String emailEnseignant) {
        return reunionRepository.findByStageEnseignantEmailIgnoreCaseOrderByDateReunionDesc(emailEnseignant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReunionSuivi> listerProchainesReunions(String emailEnseignant) {
        return reunionRepository
                .findByStageEnseignantEmailIgnoreCaseAndStatutAndDateReunionAfterOrderByDateReunionAsc(
                        emailEnseignant, StatutReunion.PLANIFIEE, LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public ReunionSuivi trouverReunion(Long reunionId, String emailEnseignant) {
        ReunionSuivi reunion = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion", reunionId));
        verifierEncadrant(reunion.getStage(), emailEnseignant);
        Hibernate.initialize(reunion.getStage().getEtudiant());
        return reunion;
    }

    @Override
    public ReunionSuivi planifierReunion(Long stageId, String emailEnseignant, ReunionSuivi reunion) {
        Stage stage = stageService.consulter(stageId, emailEnseignant);
        verifierEncadrant(stage, emailEnseignant);
        verifierDateReunion(reunion);
        reunion.setStage(stage);
        return reunionRepository.save(reunion);
    }

    @Override
    public ReunionSuivi modifierReunion(Long reunionId, String emailEnseignant, ReunionSuivi donnees) {
        ReunionSuivi reunion = trouverReunion(reunionId, emailEnseignant);
        if (reunion.getStatut() != StatutReunion.PLANIFIEE && donnees.getStatut() == StatutReunion.PLANIFIEE) {
            throw new BusinessException("Une réunion réalisée ou annulée ne peut pas redevenir planifiée");
        }
        if (!donnees.getDateReunion().equals(reunion.getDateReunion())) {
            verifierDateReunion(donnees);
        }
        reunion.setDateReunion(donnees.getDateReunion());
        reunion.setSujet(donnees.getSujet());
        reunion.setLieuOuLien(donnees.getLieuOuLien());
        reunion.setCompteRendu(donnees.getCompteRendu());
        reunion.setStatut(donnees.getStatut());
        return reunion;
    }

    @Override
    public void supprimerReunion(Long reunionId, String emailEnseignant) {
        reunionRepository.delete(trouverReunion(reunionId, emailEnseignant));
    }

    // ------------------------------------------------------------ Observations et recommandations

    @Override
    @Transactional(readOnly = true)
    public List<Observation> listerObservations(Long stageId, String emailUtilisateur) {
        stageService.consulter(stageId, emailUtilisateur);
        return observationRepository.findByStageIdOrderByDateCreationDescIdDesc(stageId);
    }

    @Override
    public Observation ajouterObservation(Long stageId, String emailEnseignant, Observation observation) {
        Stage stage = stageService.consulter(stageId, emailEnseignant);
        verifierEncadrant(stage, emailEnseignant);
        observation.setStage(stage);
        observation.setAuteur(stage.getEnseignant());
        return observationRepository.save(observation);
    }

    @Override
    public void supprimerObservation(Long observationId, String emailEnseignant) {
        Observation observation = observationRepository.findById(observationId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
        verifierEncadrant(observation.getStage(), emailEnseignant);
        observationRepository.delete(observation);
    }

    // ------------------------------------------------------------ Livrables

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> listerLivrables(Long stageId, String emailUtilisateur) {
        stageService.consulter(stageId, emailUtilisateur);
        return livrableRepository.findByStageIdOrderByDateDepotDescIdDesc(stageId);
    }

    @Override
    public Livrable deposerLivrable(Long stageId, String emailEtudiant, Livrable livrable) {
        Stage stage = stageService.consulter(stageId, emailEtudiant);
        verifierEtudiant(stage, emailEtudiant);
        if (estVide(livrable.getUrlLien()) && estVide(livrable.getDescription())) {
            throw new BusinessException("Indiquez au moins un lien ou une description du livrable");
        }
        livrable.setStage(stage);
        return livrableRepository.save(livrable);
    }

    @Override
    public void supprimerLivrable(Long livrableId, String emailEtudiant) {
        Livrable livrable = livrableRepository.findById(livrableId)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", livrableId));
        verifierEtudiant(livrable.getStage(), emailEtudiant);
        livrableRepository.delete(livrable);
    }

    // ------------------------------------------------------------ Contrôles

    private void verifierEncadrant(Stage stage, String email) {
        if (!stage.estEncadrePar(email)) {
            throw new UnauthorizedActionException("Seul l'enseignant encadrant de ce stage peut effectuer cette action");
        }
    }

    private void verifierEtudiant(Stage stage, String email) {
        if (!stage.appartientA(email)) {
            throw new UnauthorizedActionException("Vous ne pouvez agir que sur votre propre stage");
        }
    }

    /** Une réunion passée peut être enregistrée après coup, mais pas « planifiée » dans le passé. */
    private void verifierDateReunion(ReunionSuivi reunion) {
        if (reunion.getStatut() == StatutReunion.PLANIFIEE
                && reunion.getDateReunion().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Une réunion planifiée doit avoir une date à venir");
        }
    }

    private boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }
}
