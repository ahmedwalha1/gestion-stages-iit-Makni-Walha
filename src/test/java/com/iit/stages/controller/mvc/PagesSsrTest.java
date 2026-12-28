package com.iit.stages.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.iit.stages.JeuDeDonnees;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.model.enums.TypeLivrable;
import com.iit.stages.model.enums.TypeObservation;
import com.iit.stages.repository.UtilisateurRepository;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Pages Thymeleaf de l'administrateur : rendu réel de chaque gabarit, formulaires, droits d'accès et CSRF.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(JeuDeDonnees.class)
class PagesSsrTest {

    private static final String ADRESSE_CSR = "http://localhost:3000";

    @Autowired
    private MockMvc mvc;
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
    private UtilisateurRepository utilisateurRepository;

    private Long stageId;

    @BeforeEach
    void preparer() {
        donnees.reinitialiser();
        stageId = donnees.stage.getId();
    }

    // ---------------------------------------------------- Connexion et droits

    @Test
    void lAdministrateurArriveDansSonEspaceApresConnexion() throws Exception {
        mvc.perform(formLogin("/login").user(JeuDeDonnees.ADMIN).password(JeuDeDonnees.MOT_DE_PASSE))
                .andExpect(redirectedUrl("/dashboard"));
        mvc.perform(get("/dashboard").with(administrateur())).andExpect(redirectedUrl("/admin/dashboard"));

        mvc.perform(formLogin("/login").user(JeuDeDonnees.ADMIN).password("faux"))
                .andExpect(redirectedUrl("/login?error=true"));
        mvc.perform(get("/login?error=true")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Email ou mot de passe incorrect")))
                .andExpect(content().string(containsString(ADRESSE_CSR)));
    }

    @Test
    void lEnseignantEtLEtudiantSontOrientesVersLaCsr() throws Exception {
        for (RequestPostProcessor utilisateur : List.of(enseignante(), etudiante())) {
            mvc.perform(get("/dashboard").with(utilisateur)).andExpect(status().isOk())
                    .andExpect(content().string(containsString("href=\"" + ADRESSE_CSR + "\"")));
            for (String page : new String[]{"/admin/dashboard", "/admin/etudiants", "/admin/stages/" + stageId}) {
                mvc.perform(get(page).with(utilisateur)).andExpect(status().isForbidden());
            }
            envoyer("/admin/affectations", utilisateur, "stageId", stageId.toString(),
                    "enseignantId", donnees.sami.getId().toString()).andExpect(status().isForbidden());
        }
        mvc.perform(get("/admin/dashboard")).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void lesAnciennesPagesDeLEnseignantEtDeLEtudiantNExistentPlus() throws Exception {
        mvc.perform(get("/enseignant/dashboard").with(enseignante())).andExpect(status().isNotFound());
        mvc.perform(get("/etudiant/dashboard").with(etudiante())).andExpect(status().isNotFound());
    }

    @Test
    void unFormulaireSansJetonCsrfEstRefuse() throws Exception {
        mvc.perform(post("/admin/etudiants/" + donnees.karim.getId() + "/supprimer").with(administrateur()))
                .andExpect(status().isForbidden());
        assertEquals("Karim", etudiantService.trouverParId(donnees.karim.getId()).getPrenom());
    }

    @Test
    void lInscriptionPubliqueNExistePlus() throws Exception {
        long comptes = utilisateurRepository.count();
        mvc.perform(post("/register").with(csrf()).param("email", "pirate@test.demo").param("roles", "ROLE_ADMIN"))
                .andExpect(redirectedUrlPattern("**/login"));
        assertEquals(comptes, utilisateurRepository.count());
    }

    // ---------------------------------------------------- Rendu de toutes les pages

    @Test
    void toutesLesPagesDeLAdministrateurSAffichent() throws Exception {
        remplirLeSuivi();
        stageService.creer(donnees.nouveauStage(donnees.karim));
        String[] pages = {"/admin/dashboard", "/admin/statistiques", "/admin/affectations",
                "/admin/etudiants", "/admin/etudiants?motCle=ines", "/admin/etudiants?motCle=zzz", "/admin/etudiants/nouveau",
                "/admin/etudiants/" + donnees.ines.getId() + "/modifier",
                "/admin/enseignants", "/admin/enseignants/nouveau",
                "/admin/enseignants/" + donnees.leila.getId() + "/modifier",
                "/admin/entreprises", "/admin/entreprises/nouveau",
                "/admin/entreprises/" + donnees.medina.getId() + "/modifier",
                "/admin/stages", "/admin/stages?motCle=&statut=", "/admin/stages?statut=EN_COURS", "/admin/stages/nouveau",
                "/admin/stages/" + stageId, "/admin/stages/" + stageId + "/modifier"};
        for (String page : pages) {
            afficher(page, administrateur());
        }
    }

    @Test
    void leSuiviEstAfficheEnLectureSeuleEtSansInterpreterLeHtml() throws Exception {
        remplirLeSuivi();
        suiviService.ajouterObservation(stageId, JeuDeDonnees.LEILA,
                new Observation(TypeObservation.RECOMMANDATION, "<script>alert(1)</script> Ajouter des tests"));
        mvc.perform(get("/admin/stages/" + stageId).with(administrateur()))
                .andExpect(content().string(containsString("Salle B12")))
                .andExpect(content().string(containsString("Bon travail")))
                .andExpect(content().string(containsString("https://example.org/code")))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt; Ajouter des tests")));
    }

    @Test
    void lesListesSontPaginees() throws Exception {
        for (int i = 0; i < 12; i++) {
            entrepriseService.creer(new com.iit.stages.model.Entreprise("Entreprise " + i, null, null, null, null, null, null));
        }
        mvc.perform(get("/admin/entreprises").with(administrateur()))
                .andExpect(content().string(containsString("Page 1 sur 2")));
        mvc.perform(get("/admin/entreprises?page=1").with(administrateur()))
                .andExpect(content().string(containsString("Page 2 sur 2")));
        afficher("/admin/entreprises?page=-5", administrateur());
    }

    // ---------------------------------------------------- Formulaires de l'administrateur

    @Test
    void ajoutModificationEtSuppressionDUnEtudiant() throws Exception {
        envoyer("/admin/etudiants", administrateur(), "nom", "Hamdi", "prenom", "Nour", "email", "nour@test.demo",
                "motDePasse", "Secret123!", "numeroCarte", "ETU-3", "filiere", "Génie logiciel", "actif", "true")
                .andExpect(redirectedUrl("/admin/etudiants")).andExpect(flash().attributeExists("succes"));
        Long id = etudiantService.rechercher("nour", PageRequest.of(0, 1)).getContent().get(0).getId();

        envoyer("/admin/etudiants/" + id, administrateur(), "nom", "Hamdi", "prenom", "Nora", "email", "nour@test.demo",
                "motDePasse", "", "numeroCarte", "ETU-3", "filiere", "Génie logiciel", "_actif", "on")
                .andExpect(redirectedUrl("/admin/etudiants"));
        assertEquals("Nora", etudiantService.trouverParId(id).getPrenom());
        mvc.perform(formLogin("/login").user("nour@test.demo").password("Secret123!"))
                .andExpect(redirectedUrl("/login?error=true"));

        envoyer("/admin/etudiants/" + id + "/supprimer", administrateur()).andExpect(flash().attributeExists("succes"));
        envoyer("/admin/etudiants/" + donnees.ines.getId() + "/supprimer", administrateur())
                .andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void unFormulaireInvalideEstReafficheAvecSesErreurs() throws Exception {
        envoyer("/admin/etudiants", administrateur(), "nom", " ", "email", "pas-un-email")
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("formulaire", "nom", "prenom", "email", "numeroCarte", "filiere"))
                .andExpect(content().string(containsString("Le nom est obligatoire")));
        envoyer("/admin/enseignants", administrateur(), "nom", "X", "prenom", "Y", "email", JeuDeDonnees.LEILA,
                "motDePasse", "Secret123!", "matricule", "ENS-9")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Un compte existe déjà avec l&#39;email")))
                .andExpect(content().string(not(containsString("Secret123!"))));
        envoyer("/admin/stages", administrateur(), "titre", "X", "dateDebut", "pas-une-date", "dateFin", "",
                "etudiantId", "", "entrepriseId", "")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Date invalide")))
                .andExpect(content().string(containsString("Sélectionnez un étudiant")));
    }

    @Test
    void gestionDesEnseignantsEtDesEntreprises() throws Exception {
        envoyer("/admin/enseignants/" + donnees.sami.getId(), administrateur(), "nom", "Bouzid", "prenom", "Samy",
                "email", JeuDeDonnees.SAMI, "matricule", "ENS-2", "actif", "true")
                .andExpect(redirectedUrl("/admin/enseignants"));
        assertEquals("Samy", enseignantService.trouverParId(donnees.sami.getId()).getPrenom());
        envoyer("/admin/enseignants/" + donnees.sami.getId() + "/supprimer", administrateur())
                .andExpect(flash().attributeExists("succes"));

        envoyer("/admin/entreprises", administrateur(), "nom", "Cap Data", "siteWeb", "javascript:alert(1)")
                .andExpect(model().attributeHasFieldErrors("formulaire", "siteWeb"));
        envoyer("/admin/entreprises", administrateur(), "nom", "Cap Data", "siteWeb", "", "emailContact", "")
                .andExpect(redirectedUrl("/admin/entreprises"));
        envoyer("/admin/entreprises/" + donnees.medina.getId() + "/supprimer", administrateur())
                .andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void creationAffectationModificationEtSuppressionDUnStage() throws Exception {
        envoyer("/admin/stages", administrateur(), champsStage("Portail", null))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("succes"));
        Stage stage = stageService.trouverStageEtudiant(JeuDeDonnees.KARIM);
        assertEquals(StatutStage.EN_ATTENTE, stage.getStatut());

        envoyer("/admin/affectations", administrateur(), "stageId", stage.getId().toString(), "enseignantId", "")
                .andExpect(flash().attributeExists("erreur"));
        envoyer("/admin/affectations", administrateur(), "stageId", stage.getId().toString(),
                "enseignantId", donnees.sami.getId().toString()).andExpect(flash().attributeExists("succes"));
        assertEquals(StatutStage.EN_COURS, stageService.trouverStageEtudiant(JeuDeDonnees.KARIM).getStatut());

        envoyer("/admin/stages/" + stage.getId(), administrateur(), champsStage("Portail interne", donnees.leila.getId()))
                .andExpect(redirectedUrl("/admin/stages/" + stage.getId()));
        assertEquals("Portail interne", stageService.trouverStageEtudiant(JeuDeDonnees.KARIM).getTitre());
        envoyer("/admin/stages", administrateur(), champsStage("Doublon", null))
                .andExpect(content().string(containsString("a déjà un stage")));

        envoyer("/admin/stages/" + stage.getId() + "/supprimer", administrateur())
                .andExpect(redirectedUrl("/admin/stages"));
        mvc.perform(get("/admin/stages/" + stage.getId()).with(administrateur())).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------- Outils

    private RequestPostProcessor administrateur() {
        return user(JeuDeDonnees.ADMIN).roles("ADMIN");
    }

    private RequestPostProcessor enseignante() {
        return user(JeuDeDonnees.LEILA).roles("ENSEIGNANT");
    }

    private RequestPostProcessor etudiante() {
        return user(JeuDeDonnees.INES).roles("ETUDIANT");
    }

    private void afficher(String url, RequestPostProcessor utilisateur) throws Exception {
        mvc.perform(get(url).with(utilisateur)).andExpect(status().isOk())
                .andExpect(content().string(containsString("</html>")));
    }

    private ResultActions envoyer(String url, RequestPostProcessor utilisateur, String... champs) throws Exception {
        var requete = post(url).with(utilisateur).with(csrf());
        for (int i = 0; i < champs.length; i += 2) {
            requete.param(champs[i], champs[i + 1]);
        }
        return mvc.perform(requete);
    }

    private String[] champsStage(String titre, Long enseignantId) {
        return new String[]{"titre", titre, "dateDebut", LocalDate.now().toString(),
                "dateFin", LocalDate.now().plusDays(60).toString(),
                "etudiantId", donnees.karim.getId().toString(), "entrepriseId", donnees.medina.getId().toString(),
                "enseignantId", enseignantId == null ? "" : enseignantId.toString()};
    }

    private void remplirLeSuivi() {
        suiviService.planifierReunion(stageId, JeuDeDonnees.LEILA,
                new ReunionSuivi(LocalDateTime.now().plusDays(2), "Point", "Salle B12", "Notes"));
        suiviService.ajouterObservation(stageId, JeuDeDonnees.LEILA,
                new Observation(TypeObservation.OBSERVATION, "Bon travail"));
        suiviService.deposerLivrable(stageId, JeuDeDonnees.INES,
                new Livrable("Code", TypeLivrable.CODE_SOURCE, "Version 1", "https://example.org/code"));
        suiviService.evaluerEtape(donnees.stage.getEtapes().get(0).getId(), JeuDeDonnees.LEILA, StatutEtape.VALIDEE, "Bien");
        stageService.declarerAvancement(stageId, JeuDeDonnees.INES, 30, "En cours");
    }
}
