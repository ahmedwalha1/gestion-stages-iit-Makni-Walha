package com.iit.stages;

import com.iit.stages.model.Administrateur;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Entreprise;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.model.Stage;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.RoleRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.repository.UtilisateurRepository;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import com.iit.stages.service.IStageService;
import java.time.LocalDate;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Données communes aux tests d'intégration :
 * - stage de Ines, encadré par Leila ;
 * - Karim et Sami n'ont aucun lien avec ce stage (ils servent à tester les accès refusés).
 */
@TestComponent
public class JeuDeDonnees {

    public static final String MOT_DE_PASSE = "Secret123!";
    public static final String ADMIN = "admin@test.demo";
    public static final String LEILA = "leila@test.demo";
    public static final String SAMI = "sami@test.demo";
    public static final String INES = "ines@test.demo";
    public static final String KARIM = "karim@test.demo";

    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final IEtudiantService etudiantService;
    private final IEnseignantService enseignantService;
    private final IEntrepriseService entrepriseService;
    private final IStageService stageService;
    private final PasswordEncoder passwordEncoder;

    public Etudiant ines;
    public Etudiant karim;
    public Enseignant leila;
    public Enseignant sami;
    public Entreprise medina;
    public Stage stage;

    public JeuDeDonnees(RoleRepository roleRepository, UtilisateurRepository utilisateurRepository,
                        EntrepriseRepository entrepriseRepository, StageRepository stageRepository,
                        IEtudiantService etudiantService, IEnseignantService enseignantService,
                        IEntrepriseService entrepriseService, IStageService stageService,
                        PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.passwordEncoder = passwordEncoder;
    }

    public void reinitialiser() {
        stageRepository.deleteAll();
        entrepriseRepository.deleteAll();
        utilisateurRepository.deleteAll();

        Role role = roleRepository.save(new Role("ROLE_ADMIN", "Administrateur pédagogique"));
        Administrateur admin = new Administrateur("Rekaya", "Nadia", ADMIN,
                passwordEncoder.encode(MOT_DE_PASSE), null, "Responsable");
        admin.ajouterRole(role);
        utilisateurRepository.save(admin);

        leila = enseignantService.creer(new Enseignant("Kammoun", "Leila", LEILA, MOT_DE_PASSE,
                null, "ENS-1", "Génie logiciel", null));
        sami = enseignantService.creer(new Enseignant("Bouzid", "Sami", SAMI, MOT_DE_PASSE,
                null, "ENS-2", null, null));
        ines = etudiantService.creer(new Etudiant("Ben Salah", "Ines", INES, MOT_DE_PASSE,
                null, "ETU-1", "Génie logiciel", null, null));
        karim = etudiantService.creer(new Etudiant("Jaziri", "Karim", KARIM, MOT_DE_PASSE,
                null, "ETU-2", "Réseaux", null, null));
        medina = entrepriseService.creer(new Entreprise("Medina Soft", null, null, "Sfax", null, null, null));

        Stage nouveau = nouveauStage(ines);
        nouveau.setEnseignant(leila);
        stage = stageService.creer(nouveau);
    }

    public Stage nouveauStage(Etudiant etudiant) {
        return new Stage("Plateforme de réservation", "Description", "Java",
                LocalDate.now(), LocalDate.now().plusDays(100), etudiant, medina);
    }
}
