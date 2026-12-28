package com.iit.stages.service;

import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.enums.StatutEtape;
import java.util.List;

/**
 * Suivi pédagogique d'un stage : étapes, réunions, observations et livrables.
 * Chaque méthode reçoit l'email de l'utilisateur connecté et contrôle ses droits.
 */
public interface ISuiviStageService {

    List<EtapeProgression> listerEtapes(Long stageId, String emailUtilisateur);

    EtapeProgression evaluerEtape(Long etapeId, String emailEnseignant, StatutEtape decision, String commentaire);

    List<ReunionSuivi> listerReunions(Long stageId, String emailUtilisateur);

    List<ReunionSuivi> listerReunionsEnseignant(String emailEnseignant);

    List<ReunionSuivi> listerProchainesReunions(String emailEnseignant);

    ReunionSuivi trouverReunion(Long reunionId, String emailEnseignant);

    ReunionSuivi planifierReunion(Long stageId, String emailEnseignant, ReunionSuivi reunion);

    ReunionSuivi modifierReunion(Long reunionId, String emailEnseignant, ReunionSuivi donnees);

    void supprimerReunion(Long reunionId, String emailEnseignant);

    List<Observation> listerObservations(Long stageId, String emailUtilisateur);

    Observation ajouterObservation(Long stageId, String emailEnseignant, Observation observation);

    void supprimerObservation(Long observationId, String emailEnseignant);

    List<Livrable> listerLivrables(Long stageId, String emailUtilisateur);

    Livrable deposerLivrable(Long stageId, String emailEtudiant, Livrable livrable);

    void supprimerLivrable(Long livrableId, String emailEtudiant);
}
