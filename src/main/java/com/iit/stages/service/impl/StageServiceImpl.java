package com.iit.stages.service.impl;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.exception.ResourceNotFoundException;
import com.iit.stages.exception.UnauthorizedActionException;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Stage;
import com.iit.stages.model.Utilisateur;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.repository.UtilisateurRepository;
import com.iit.stages.service.IStageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StageServiceImpl implements IStageService {

    /** Étapes créées avec chaque stage : { titre, description }. */
    private static final String[][] ETAPES_STANDARD = {
            {"Cahier des charges", "Périmètre, besoins et planning prévisionnel"},
            {"Conception", "Architecture, diagrammes UML et modèle de données"},
            {"Réalisation", "Développement, intégration et tests"},
            {"Rapport", "Rédaction et relecture du rapport de stage"},
            {"Présentation", "Support de présentation et démonstration"}
    };

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final UtilisateurRepository utilisateurRepository;

    public StageServiceImpl(StageRepository stageRepository,
                            EtudiantRepository etudiantRepository,
                            EnseignantRepository enseignantRepository,
                            EntrepriseRepository entrepriseRepository,
                            UtilisateurRepository utilisateurRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // ------------------------------------------------------------ Consultation

    @Override
    @Transactional(readOnly = true)
    public Page<Stage> rechercher(String motCle, StatutStage statut, Pageable pageable) {
        String filtre = motCle == null ? "" : motCle.trim();
        Page<Stage> page = stageRepository.rechercher(filtre, statut, pageable);
        chargerEtapes(page.getContent());
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerAffectables() {
        List<Stage> stages = stageRepository.findAffectables();
        chargerEtapes(stages);
        return stages;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> listerParEnseignant(String emailEnseignant) {
        List<Stage> stages = stageRepository.findByEnseignantEmailIgnoreCaseOrderByDateDebutDesc(emailEnseignant);
        chargerEtapes(stages);
        return stages;
    }

    @Override
    @Transactional(readOnly = true)
    public Stage consulter(Long id, String emailUtilisateur) {
        Stage stage = trouver(id);
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(emailUtilisateur)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + emailUtilisateur));
        if (!stage.estAccessiblePar(utilisateur)) {
            throw new UnauthorizedActionException("Vous n'avez pas accès à ce stage");
        }
        return stage;
    }

    /** Un étudiant peut avoir un ancien stage terminé : on renvoie le plus récent. */
    @Override
    @Transactional(readOnly = true)
    public Stage trouverStageEtudiant(String emailEtudiant) {
        List<Stage> stages = stageRepository.findByEtudiantEmailIgnoreCaseOrderByDateDebutDesc(emailEtudiant);
        if (stages.isEmpty()) {
            throw new ResourceNotFoundException("Aucun stage n'est encore enregistré pour votre compte");
        }
        Stage stage = stages.get(0);
        Hibernate.initialize(stage.getEtapes());
        return stage;
    }

    // ------------------------------------------------------------ Gestion (administrateur)

    @Override
    public Stage creer(Stage stage) {
        verifierDates(stage);
        stage.setEtudiant(trouverEtudiantDisponible(stage.getEtudiant().getId()));
        stage.setEntreprise(trouverEntreprise(stage.getEntreprise().getId()));
        stage.setEnseignant(trouverEnseignantFacultatif(stage.getEnseignant()));
        ajouterEtapesStandard(stage);
        stage.actualiserStatut();
        return stageRepository.save(stage);
    }

    @Override
    public Stage modifier(Long id, Stage donnees) {
        verifierDates(donnees);
        Stage stage = trouver(id);

        Long nouvelEtudiantId = donnees.getEtudiant().getId();
        if (!stage.getEtudiant().getId().equals(nouvelEtudiantId)) {
            stage.setEtudiant(trouverEtudiantDisponible(nouvelEtudiantId));
        }
        stage.setEntreprise(trouverEntreprise(donnees.getEntreprise().getId()));
        stage.setEnseignant(trouverEnseignantFacultatif(donnees.getEnseignant()));
        stage.setTitre(donnees.getTitre());
        stage.setDescription(donnees.getDescription());
        stage.setTechnologies(donnees.getTechnologies());
        stage.setDateDebut(donnees.getDateDebut());
        stage.setDateFin(donnees.getDateFin());
        stage.actualiserStatut();
        return stage;
    }

    @Override
    public void supprimer(Long id) {
        stageRepository.delete(trouver(id));
    }

    @Override
    public Stage affecterEnseignant(Long stageId, Long enseignantId) {
        Stage stage = trouver(stageId);
        if (stage.getStatut() == StatutStage.TERMINE) {
            throw new BusinessException("Ce stage est terminé : son encadrant ne peut plus être changé");
        }
        stage.setEnseignant(trouverEnseignant(enseignantId));
        stage.actualiserStatut();
        return stage;
    }

    // ------------------------------------------------------------ Avancement (étudiant)

    @Override
    public Stage declarerAvancement(Long stageId, String emailEtudiant, int pourcentage, String commentaire) {
        if (pourcentage < 0 || pourcentage > 100) {
            throw new BusinessException("L'avancement doit être compris entre 0 et 100 %");
        }
        Stage stage = trouver(stageId);
        if (!stage.appartientA(emailEtudiant)) {
            throw new UnauthorizedActionException("Vous ne pouvez déclarer que l'avancement de votre propre stage");
        }
        stage.setAvancementDeclare(pourcentage);
        stage.setCommentaireAvancement(commentaire);
        stage.setDateAvancement(LocalDateTime.now());
        return stage;
    }

    // ------------------------------------------------------------ Méthodes internes

    private Stage trouver(Long id) {
        Stage stage = stageRepository.findAvecDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
        Hibernate.initialize(stage.getEtapes());
        return stage;
    }

    /** Charge les étapes avant la fin de la transaction, car les vues s'exécutent après. */
    private void chargerEtapes(List<Stage> stages) {
        for (Stage stage : stages) {
            Hibernate.initialize(stage.getEtapes());
        }
    }

    private Etudiant trouverEtudiantDisponible(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
        if (stageRepository.existsByEtudiantIdAndStatutNot(id, StatutStage.TERMINE)) {
            throw new BusinessException(etudiant.getNomComplet() + " a déjà un stage qui n'est pas terminé");
        }
        return etudiant;
    }

    private Entreprise trouverEntreprise(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }

    private Enseignant trouverEnseignant(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    private Enseignant trouverEnseignantFacultatif(Enseignant enseignant) {
        return enseignant == null ? null : trouverEnseignant(enseignant.getId());
    }

    private void verifierDates(Stage stage) {
        if (stage.getDateFin().isBefore(stage.getDateDebut())) {
            throw new BusinessException("La date de fin doit être postérieure à la date de début");
        }
    }

    /** Répartit les échéances des étapes régulièrement sur la durée du stage. */
    private void ajouterEtapesStandard(Stage stage) {
        long dureeEnJours = ChronoUnit.DAYS.between(stage.getDateDebut(), stage.getDateFin());
        for (int i = 0; i < ETAPES_STANDARD.length; i++) {
            int ordre = i + 1;
            LocalDate echeance = stage.getDateDebut().plusDays(dureeEnJours * ordre / ETAPES_STANDARD.length);
            stage.ajouterEtape(new EtapeProgression(ordre, ETAPES_STANDARD[i][0], ETAPES_STANDARD[i][1], echeance));
        }
    }
}
