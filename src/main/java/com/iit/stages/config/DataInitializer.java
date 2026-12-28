package com.iit.stages.config;

import com.iit.stages.model.Administrateur;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Role;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutReunion;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.model.enums.TypeObservation;
import com.iit.stages.repository.RoleRepository;
import com.iit.stages.repository.UtilisateurRepository;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crée les comptes et stages de démonstration au premier démarrage (personnes fictives).
 * Si la base contient déjà un utilisateur, rien n'est modifié.
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final String MDP_ADMIN = "Admin123!";
    private static final String MDP_ENSEIGNANT = "Enseignant123!";
    private static final String MDP_ETUDIANT = "Etudiant123!";

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final IEtudiantService etudiantService;
    private final IEnseignantService enseignantService;
    private final IEntrepriseService entrepriseService;
    private final IStageService stageService;
    private final ISuiviStageService suiviService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UtilisateurRepository utilisateurRepository,
                           IEtudiantService etudiantService,
                           IEnseignantService enseignantService,
                           IEntrepriseService entrepriseService,
                           IStageService stageService,
                           ISuiviStageService suiviService,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }
        creerAdministrateur();

        Enseignant leila = enseignantService.creer(new Enseignant("Kammoun", "Leila", "leila.kammoun@iit.demo",
                MDP_ENSEIGNANT, "74 100 201", "ENS-001", "Génie logiciel", "Maître assistante"));
        Enseignant sami = enseignantService.creer(new Enseignant("Bouzid", "Sami", "sami.bouzid@iit.demo",
                MDP_ENSEIGNANT, "74 100 202", "ENS-002", "Science des données", "Maître de conférences"));
        enseignantService.creer(new Enseignant("Mezghani", "Hana", "hana.mezghani@iit.demo",
                MDP_ENSEIGNANT, "74 100 203", "ENS-003", "Réseaux et cloud", "Assistante"));

        Etudiant ines = creerEtudiant("Ben Salah", "Ines", "ETU-001", "Génie logiciel");
        Etudiant karim = creerEtudiant("Jaziri", "Karim", "ETU-002", "Science des données");
        Etudiant salma = creerEtudiant("Gharbi", "Salma", "ETU-003", "Génie logiciel");
        Etudiant omar = creerEtudiant("Mansour", "Omar", "ETU-004", "Réseaux et cloud");
        Etudiant nour = creerEtudiant("Hamdi", "Nour", "ETU-005", "Génie logiciel");
        creerEtudiant("Cherif", "Rania", "ETU-006", "Science des données");

        Entreprise medina = entrepriseService.creer(new Entreprise("Medina Soft", "Édition de logiciels",
                "12 rue des Oliviers", "Sfax", "stages@medinasoft.demo", "74 200 301", "Amel Trigui"));
        Entreprise capData = entrepriseService.creer(new Entreprise("Cap Data", "Conseil et données",
                "8 avenue de la République", "Tunis", "rh@capdata.demo", "71 200 302", "Hichem Louati"));
        Entreprise atlas = entrepriseService.creer(new Entreprise("Atlas Énergie", "Énergie",
                "Zone industrielle Sud", "Sousse", "contact@atlas.demo", "73 200 303", "Mouna Ayadi"));

        creerStageEnCours(ines, leila, medina);
        creerStageAvecEtapeARevoir(karim, sami, capData);
        creerStageTermine(salma, leila, atlas);
        creerStageDebutant(omar, sami, medina);
        creerStageSansEncadrant(nour, capData);
        // Rania Cherif n'a pas encore de stage : son espace affiche l'état vide.
    }

    private void creerAdministrateur() {
        Role role = roleRepository.save(new Role("ROLE_ADMIN", "Administrateur pédagogique"));
        Administrateur admin = new Administrateur("Rekaya", "Nadia", "admin@iit.demo",
                passwordEncoder.encode(MDP_ADMIN), "74 100 100", "Responsable des stages");
        admin.ajouterRole(role);
        utilisateurRepository.save(admin);
    }

    private Etudiant creerEtudiant(String nom, String prenom, String carte, String filiere) {
        String email = (prenom + "." + nom).toLowerCase().replace(" ", "") + "@iit.demo";
        return etudiantService.creer(new Etudiant(nom, prenom, email, MDP_ETUDIANT, "55 300 400",
                carte, filiere, "3e année ingénieur", "2026-2027"));
    }

    private void creerStageEnCours(Etudiant etudiant, Enseignant encadrant, Entreprise entreprise) {
        Stage stage = creerStage("Plateforme de réservation en ligne",
                "Concevoir et développer une application de réservation de salles pour les clients de l'entreprise.",
                "Java, Spring Boot, MySQL", 70, 50, etudiant, encadrant, entreprise);
        evaluer(stage, 1, StatutEtape.VALIDEE, "Périmètre clair et planning réaliste.");
        evaluer(stage, 2, StatutEtape.VALIDEE, "Modèle de données cohérent.");
        deposer(stage, "Cahier des charges", TypeLivrable.CAHIER_DES_CHARGES, "Version validée avec l'entreprise.",
                "https://example.org/ines/cahier-des-charges");
        deposer(stage, "Dépôt du code", TypeLivrable.CODE_SOURCE, null, "https://example.org/ines/code");
        observer(stage, TypeObservation.OBSERVATION, "Bonne maîtrise des besoins et échanges réguliers avec l'entreprise.");
        observer(stage, TypeObservation.RECOMMANDATION, "Écrire les tests des services avant de commencer les écrans.");
        reunion(stage, -21, "Revue de la conception", "Salle B12", StatutReunion.REALISEE,
                "Diagrammes validés. Prochaine étape : le module de réservation.");
        reunion(stage, 4, "Point sur la réalisation", "Visioconférence", StatutReunion.PLANIFIEE, null);
        stageService.declarerAvancement(stage.getId(), etudiant.getEmail(), 55,
                "Le module de réservation fonctionne, la gestion des conflits reste à terminer.");
    }

    private void creerStageAvecEtapeARevoir(Etudiant etudiant, Enseignant encadrant, Entreprise entreprise) {
        Stage stage = creerStage("Prévision des ventes",
                "Construire un tableau de bord et un modèle de prévision à partir de l'historique des ventes.",
                "Python, SQL", 55, 65, etudiant, encadrant, entreprise);
        evaluer(stage, 1, StatutEtape.VALIDEE, "Objectifs bien définis.");
        evaluer(stage, 2, StatutEtape.A_REVOIR, "Préciser les sources de données et leur fréquence de mise à jour.");
        deposer(stage, "Note de cadrage", TypeLivrable.CAHIER_DES_CHARGES,
                "Document remis en main propre à l'encadrant.", null);
        observer(stage, TypeObservation.RECOMMANDATION, "Comparer le modèle à une prévision naïve avant de l'enrichir.");
        reunion(stage, 2, "Reprise de la conception", "Salle C04", StatutReunion.PLANIFIEE, null);
        stageService.declarerAvancement(stage.getId(), etudiant.getEmail(), 30,
                "Nettoyage des données terminé, conception en cours de correction.");
    }

    private void creerStageTermine(Etudiant etudiant, Enseignant encadrant, Entreprise entreprise) {
        Stage stage = creerStage("Suivi de consommation énergétique",
                "Réaliser une application web de suivi des relevés de compteurs.",
                "Java, Thymeleaf, Docker", 130, -10, etudiant, encadrant, entreprise);
        for (int ordre = 1; ordre <= stage.getEtapes().size(); ordre++) {
            evaluer(stage, ordre, StatutEtape.VALIDEE, null);
        }
        deposer(stage, "Rapport final", TypeLivrable.RAPPORT_FINAL, "Version définitive.",
                "https://example.org/salma/rapport");
        observer(stage, TypeObservation.OBSERVATION, "Travail complet, livré dans les délais.");
        stageService.declarerAvancement(stage.getId(), etudiant.getEmail(), 100, "Stage terminé.");
    }

    private void creerStageDebutant(Etudiant etudiant, Enseignant encadrant, Entreprise entreprise) {
        creerStage("Automatisation des déploiements",
                "Mettre en place une chaîne de déploiement pour les applications internes.",
                "Docker, Linux", 5, 115, etudiant, encadrant, entreprise);
    }

    private void creerStageSansEncadrant(Etudiant etudiant, Entreprise entreprise) {
        creerStage("Portail de documentation interne",
                "Centraliser la documentation technique et faciliter la recherche.",
                "JavaScript, API REST", 0, 120, etudiant, null, entreprise);
    }

    private Stage creerStage(String titre, String description, String technologies,
                             int debutIlYA, int finDans,
                             Etudiant etudiant, Enseignant encadrant, Entreprise entreprise) {
        LocalDate aujourdhui = LocalDate.now();
        Stage stage = new Stage(titre, description, technologies,
                aujourdhui.minusDays(debutIlYA), aujourdhui.plusDays(finDans), etudiant, entreprise);
        stage.setEnseignant(encadrant);
        return stageService.creer(stage);
    }

    private void evaluer(Stage stage, int ordre, StatutEtape decision, String commentaire) {
        suiviService.evaluerEtape(stage.getEtapes().get(ordre - 1).getId(),
                stage.getEnseignant().getEmail(), decision, commentaire);
    }

    private void deposer(Stage stage, String titre, TypeLivrable type, String description, String lien) {
        suiviService.deposerLivrable(stage.getId(), stage.getEtudiant().getEmail(),
                new Livrable(titre, type, description, lien));
    }

    private void observer(Stage stage, TypeObservation type, String contenu) {
        suiviService.ajouterObservation(stage.getId(), stage.getEnseignant().getEmail(),
                new Observation(type, contenu));
    }

    private void reunion(Stage stage, int dansJours, String sujet, String lieu,
                         StatutReunion statut, String compteRendu) {
        LocalDateTime date = LocalDate.now().plusDays(dansJours).atTime(10, 0);
        ReunionSuivi reunion = new ReunionSuivi(date, sujet, lieu, compteRendu);
        reunion.setStatut(statut);
        suiviService.planifierReunion(stage.getId(), stage.getEnseignant().getEmail(), reunion);
    }
}
