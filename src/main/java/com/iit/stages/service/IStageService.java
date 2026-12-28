package com.iit.stages.service;

import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Gestion et consultation des stages. Les méthodes qui reçoivent un email
 * vérifient que cet utilisateur a le droit d'agir sur le stage demandé.
 */
public interface IStageService {

    Page<Stage> rechercher(String motCle, StatutStage statut, Pageable pageable);

    List<Stage> listerAffectables();

    List<Stage> listerParEnseignant(String emailEnseignant);

    Stage consulter(Long id, String emailUtilisateur);

    Stage trouverStageEtudiant(String emailEtudiant);

    Stage creer(Stage stage);

    Stage modifier(Long id, Stage donnees);

    void supprimer(Long id);

    Stage affecterEnseignant(Long stageId, Long enseignantId);

    Stage declarerAvancement(Long stageId, String emailEtudiant, int pourcentage, String commentaire);
}
