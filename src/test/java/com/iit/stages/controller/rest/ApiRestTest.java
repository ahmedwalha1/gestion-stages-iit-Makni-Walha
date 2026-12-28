package com.iit.stages.controller.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iit.stages.JeuDeDonnees;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * API REST de bout en bout : vraie connexion, vrai jeton JWT, vraie base H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(JeuDeDonnees.class)
class ApiRestTest {

    private static final String API = "/api/v1";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private JeuDeDonnees donnees;

    private Long stageId;

    @BeforeEach
    void preparer() {
        donnees.reinitialiser();
        stageId = donnees.stage.getId();
    }

    // ---------------------------------------------------- Authentification

    @Test
    void connexionRefuseeAvecUnMauvaisMotDePasse() throws Exception {
        mvc.perform(post(API + "/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + JeuDeDonnees.ADMIN + "\",\"motDePasse\":\"faux\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sansJetonOuAvecUnJetonInvalideLApiRepond401() throws Exception {
        mvc.perform(get(API + "/stages")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
        mvc.perform(get(API + "/stages").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void lInscriptionPubliqueNExistePlus() throws Exception {
        mvc.perform(post(API + "/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void leCompteConnecteEstRenvoyeSansMotDePasse() throws Exception {
        appeler(JeuDeDonnees.INES, HttpMethod.GET, "/auth/me", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Ines"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ETUDIANT"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    void seuleLOrigineDeLaCsrEstAutorisee() throws Exception {
        mvc.perform(options(API + "/stages").header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mvc.perform(options(API + "/stages").header("Origin", "http://autre-site.test")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------- Autorisations par rôle

    @Test
    void lesRessourcesDeLAdministrateurSontInterditesAuxAutresRoles() throws Exception {
        String[] chemins = {"/etudiants", "/enseignants", "/entreprises", "/stages", "/stages/affectables", "/statistiques"};
        for (String chemin : chemins) {
            appeler(JeuDeDonnees.ADMIN, HttpMethod.GET, chemin, null).andExpect(status().isOk());
            appeler(JeuDeDonnees.LEILA, HttpMethod.GET, chemin, null).andExpect(status().isForbidden());
            appeler(JeuDeDonnees.INES, HttpMethod.GET, chemin, null).andExpect(status().isForbidden());
        }
    }

    @Test
    void unStageNEstVisibleQueParLesPersonnesConcernees() throws Exception {
        String[] ressources = {"", "/etapes", "/reunions", "/observations", "/livrables"};
        for (String ressource : ressources) {
            String chemin = "/stages/" + stageId + ressource;
            appeler(JeuDeDonnees.ADMIN, HttpMethod.GET, chemin, null).andExpect(status().isOk());
            appeler(JeuDeDonnees.LEILA, HttpMethod.GET, chemin, null).andExpect(status().isOk());
            appeler(JeuDeDonnees.INES, HttpMethod.GET, chemin, null).andExpect(status().isOk());
            appeler(JeuDeDonnees.SAMI, HttpMethod.GET, chemin, null).andExpect(status().isForbidden());
            appeler(JeuDeDonnees.KARIM, HttpMethod.GET, chemin, null).andExpect(status().isForbidden());
        }
    }

    // ---------------------------------------------------- Administrateur

    @Test
    void crudCompletDUnEtudiant() throws Exception {
        String corps = """
                {"nom":"Hamdi","prenom":"Nour","email":"nour@test.demo","motDePasse":"Secret123!",
                 "numeroCarte":"ETU-3","filiere":"Génie logiciel"}""";
        JsonNode cree = lire(appeler(JeuDeDonnees.ADMIN, HttpMethod.POST, "/etudiants", corps)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.motDePasse").doesNotExist()));
        String chemin = "/etudiants/" + cree.get("id").asLong();

        appeler(JeuDeDonnees.ADMIN, HttpMethod.POST, "/etudiants", corps).andExpect(status().isConflict());
        appeler(JeuDeDonnees.ADMIN, HttpMethod.PUT, chemin,
                corps.replace("Nour", "Nora").replace("\"motDePasse\":\"Secret123!\",", "").replace("}", ",\"actif\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Nora")).andExpect(jsonPath("$.actif").value(false));
        appeler(JeuDeDonnees.ADMIN, HttpMethod.GET, "/etudiants?motCle=nora", null)
                .andExpect(jsonPath("$.totalElements").value(1));
        // un compte désactivé ne peut plus se connecter
        mvc.perform(connexion("nour@test.demo")).andExpect(status().isUnauthorized());
        appeler(JeuDeDonnees.ADMIN, HttpMethod.DELETE, chemin, null).andExpect(status().isNoContent());
        appeler(JeuDeDonnees.ADMIN, HttpMethod.GET, chemin, null).andExpect(status().isNotFound());
    }

    @Test
    void crudCompletDUnEnseignantEtDUneEntreprise() throws Exception {
        String enseignant = """
                {"nom":"Mezghani","prenom":"Hana","email":"hana@test.demo","motDePasse":"Secret123!","matricule":"ENS-3"}""";
        long id = lire(appeler(JeuDeDonnees.ADMIN, HttpMethod.POST, "/enseignants", enseignant)
                .andExpect(status().isCreated())).get("id").asLong();
        appeler(JeuDeDonnees.ADMIN, HttpMethod.PUT, "/enseignants/" + id, enseignant.replace("Hana", "Hanna"))
                .andExpect(jsonPath("$.prenom").value("Hanna"));
        appeler(JeuDeDonnees.ADMIN, HttpMethod.DELETE, "/enseignants/" + id, null).andExpect(status().isNoContent());

        String entreprise = "{\"nom\":\"Cap Data\",\"ville\":\"Tunis\"}";
        id = lire(appeler(JeuDeDonnees.ADMIN, HttpMethod.POST, "/entreprises", entreprise)
                .andExpect(status().isCreated())).get("id").asLong();
        appeler(JeuDeDonnees.ADMIN, HttpMethod.PUT, "/entreprises/" + id, entreprise.replace("Tunis", "Sousse"))
                .andExpect(jsonPath("$.ville").value("Sousse"));
        appeler(JeuDeDonnees.ADMIN, HttpMethod.DELETE, "/entreprises/" + id, null).andExpect(status().isNoContent());
        appeler(JeuDeDonnees.ADMIN, HttpMethod.DELETE, "/entreprises/" + donnees.medina.getId(), null)
                .andExpect(status().isBadRequest());
    }

    @Test
    void creationDUnStagePuisAffectationDUnEnseignant() throws Exception {
        String corps = """
                {"titre":"Portail interne","dateDebut":"%s","dateFin":"%s","etudiantId":%d,"entrepriseId":%d}"""
                .formatted(LocalDate.now(), LocalDate.now().plusDays(60), donnees.karim.getId(), donnees.medina.getId());
        long id = lire(appeler(JeuDeDonnees.ADMIN, HttpMethod.POST, "/stages", corps)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.etapesTotal").value(5))).get("id").asLong();

        appeler(JeuDeDonnees.ADMIN, HttpMethod.PATCH, "/stages/" + id + "/affectation",
                "{\"enseignantId\":" + donnees.sami.getId() + "}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.enseignantNomComplet").value("Sami Bouzid"));
        appeler(JeuDeDonnees.SAMI, HttpMethod.GET, "/stages/mes-etudiants", null)
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].etudiantNomComplet").value("Karim Jaziri"));
        appeler(JeuDeDonnees.ADMIN, HttpMethod.PUT, "/stages/" + id, corps.replace("Portail interne", "Portail"))
                .andExpect(jsonPath("$.titre").value("Portail"));
        appeler(JeuDeDonnees.ADMIN, HttpMethod.DELETE, "/stages/" + id, null).andExpect(status().isNoContent());
    }

    @Test
    void lesStatistiquesSontCalculees() throws Exception {
        appeler(JeuDeDonnees.ADMIN, HttpMethod.GET, "/statistiques", null)
                .andExpect(jsonPath("$.totalStages").value(1))
                .andExpect(jsonPath("$.stagesParStatut['En cours']").value(1))
                .andExpect(jsonPath("$.stagesParFiliere['Génie logiciel']").value(1));
    }

    // ---------------------------------------------------- Enseignant et étudiant

    @Test
    void suiviCompletEntreLEnseignantEtLEtudiant() throws Exception {
        String base = "/stages/" + stageId;

        appeler(JeuDeDonnees.INES, HttpMethod.PATCH, base + "/avancement",
                "{\"pourcentage\":40,\"commentaire\":\"Écrans terminés\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.avancementDeclare").value(40));

        long etapeId = lire(appeler(JeuDeDonnees.INES, HttpMethod.GET, base + "/etapes", null)).get(0).get("id").asLong();
        appeler(JeuDeDonnees.INES, HttpMethod.PATCH, "/etapes/" + etapeId + "/validation", "{\"statut\":\"VALIDEE\"}")
                .andExpect(status().isForbidden());
        appeler(JeuDeDonnees.LEILA, HttpMethod.PATCH, "/etapes/" + etapeId + "/validation",
                "{\"statut\":\"VALIDEE\",\"commentaire\":\"Conforme\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("VALIDEE"));

        long obsId = lire(appeler(JeuDeDonnees.LEILA, HttpMethod.POST, base + "/observations",
                "{\"type\":\"RECOMMANDATION\",\"contenu\":\"Ajouter des tests\"}")
                .andExpect(status().isCreated())).get("id").asLong();
        appeler(JeuDeDonnees.INES, HttpMethod.GET, base + "/observations", null)
                .andExpect(jsonPath("$[0].type").value("RECOMMANDATION"))
                .andExpect(jsonPath("$[0].auteurNomComplet").value("Leila Kammoun"));
        appeler(JeuDeDonnees.INES, HttpMethod.POST, base + "/observations", "{\"contenu\":\"x\"}")
                .andExpect(status().isForbidden());

        String reunion = "{\"sujet\":\"Point\",\"dateReunion\":\"" + LocalDateTime.now().plusDays(2).withNano(0) + "\"}";
        long reunionId = lire(appeler(JeuDeDonnees.LEILA, HttpMethod.POST, base + "/reunions", reunion)
                .andExpect(status().isCreated())).get("id").asLong();
        appeler(JeuDeDonnees.INES, HttpMethod.GET, base + "/reunions", null).andExpect(jsonPath("$", hasSize(1)));
        appeler(JeuDeDonnees.INES, HttpMethod.DELETE, "/reunions/" + reunionId, null).andExpect(status().isForbidden());
        appeler(JeuDeDonnees.LEILA, HttpMethod.GET, "/reunions/prochaines", null).andExpect(jsonPath("$", hasSize(1)));
        appeler(JeuDeDonnees.LEILA, HttpMethod.PUT, "/reunions/" + reunionId,
                reunion.replace("}", ",\"statut\":\"REALISEE\",\"compteRendu\":\"Fait\"}"))
                .andExpect(jsonPath("$.statut").value("REALISEE"));

        long livrableId = lire(appeler(JeuDeDonnees.INES, HttpMethod.POST, base + "/livrables",
                "{\"titre\":\"Code\",\"type\":\"CODE_SOURCE\",\"urlLien\":\"https://example.org/code\"}")
                .andExpect(status().isCreated())).get("id").asLong();
        appeler(JeuDeDonnees.LEILA, HttpMethod.GET, base + "/livrables", null)
                .andExpect(jsonPath("$[0].urlLien").value("https://example.org/code"));
        appeler(JeuDeDonnees.KARIM, HttpMethod.DELETE, "/livrables/" + livrableId, null).andExpect(status().isForbidden());

        appeler(JeuDeDonnees.INES, HttpMethod.DELETE, "/livrables/" + livrableId, null).andExpect(status().isNoContent());
        appeler(JeuDeDonnees.LEILA, HttpMethod.DELETE, "/observations/" + obsId, null).andExpect(status().isNoContent());
        appeler(JeuDeDonnees.LEILA, HttpMethod.DELETE, "/reunions/" + reunionId, null).andExpect(status().isNoContent());

        appeler(JeuDeDonnees.INES, HttpMethod.GET, "/stages/mon-stage", null)
                .andExpect(jsonPath("$.avancementDeclare").value(40))
                .andExpect(jsonPath("$.etapesValidees").value(1));
    }

    @Test
    void unAutreEnseignantNePeutRienChangerAuSuivi() throws Exception {
        String base = "/stages/" + stageId;
        long etapeId = donnees.stage.getEtapes().get(0).getId();
        appeler(JeuDeDonnees.SAMI, HttpMethod.PATCH, "/etapes/" + etapeId + "/validation", "{\"statut\":\"VALIDEE\"}")
                .andExpect(status().isForbidden());
        appeler(JeuDeDonnees.SAMI, HttpMethod.POST, base + "/observations", "{\"type\":\"OBSERVATION\",\"contenu\":\"x\"}")
                .andExpect(status().isForbidden());
        appeler(JeuDeDonnees.LEILA, HttpMethod.GET, base + "/etapes", null)
                .andExpect(jsonPath("$[0].statut").value("A_FAIRE"));
        appeler(JeuDeDonnees.LEILA, HttpMethod.GET, base + "/observations", null).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void unEtudiantSansStageRecoitUneReponse404Explicite() throws Exception {
        appeler(JeuDeDonnees.KARIM, HttpMethod.GET, "/stages/mon-stage", null)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Aucun stage n'est encore enregistré pour votre compte"));
    }

    // ---------------------------------------------------- Validation des données

    @Test
    void lesDonneesInvalidesRenvoient400AvecLeChampConcerne() throws Exception {
        String base = "/stages/" + stageId;
        appeler(JeuDeDonnees.LEILA, HttpMethod.POST, base + "/reunions", "{\"sujet\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.sujet").exists())
                .andExpect(jsonPath("$.fieldErrors.dateReunion").exists());
        appeler(JeuDeDonnees.INES, HttpMethod.POST, base + "/livrables",
                "{\"titre\":\"x\",\"type\":\"AUTRE\",\"urlLien\":\"javascript:alert(1)\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.urlLien").exists());
        appeler(JeuDeDonnees.INES, HttpMethod.PATCH, base + "/avancement", "{}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.pourcentage").exists());
        for (String invalide : new String[]{"150", "-1", "\"abc\""}) {
            appeler(JeuDeDonnees.INES, HttpMethod.PATCH, base + "/avancement", "{\"pourcentage\":" + invalide + "}")
                    .andExpect(status().isBadRequest());
        }
        appeler(JeuDeDonnees.INES, HttpMethod.POST, base + "/livrables", "{\"titre\":\"Vide\",\"type\":\"AUTRE\"}")
                .andExpect(status().isBadRequest());
        appeler(JeuDeDonnees.LEILA, HttpMethod.POST, base + "/reunions",
                "{\"sujet\":\"Point\",\"dateReunion\":\"2020-01-01T10:00:00\",\"statut\":\"PLANIFIEE\"}")
                .andExpect(status().isBadRequest());
        appeler(JeuDeDonnees.LEILA, HttpMethod.POST, base + "/observations", "{\"type\":\"OBSERVATION\",\"contenu\":\" \"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.contenu").exists());
        appeler(JeuDeDonnees.ADMIN, HttpMethod.POST, "/stages", "{ceci n'est pas du JSON")
                .andExpect(status().isBadRequest());
        appeler(JeuDeDonnees.ADMIN, HttpMethod.GET, "/etudiants/abc", null).andExpect(status().isBadRequest());
        appeler(JeuDeDonnees.ADMIN, HttpMethod.GET, "/etudiants?page=-1", null).andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------- Outils

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder connexion(String email) {
        return post(API + "/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + JeuDeDonnees.MOT_DE_PASSE + "\"}");
    }

    private ResultActions appeler(String email, HttpMethod methode, String chemin, String corps) throws Exception {
        String jeton = lire(mvc.perform(connexion(email)).andExpect(status().isOk())).get("token").asText();
        var requete = request(methode, API + chemin).header("Authorization", "Bearer " + jeton);
        if (corps != null) {
            requete.contentType(MediaType.APPLICATION_JSON).content(corps);
        }
        return mvc.perform(requete);
    }

    private JsonNode lire(ResultActions resultat) throws Exception {
        return json.readTree(resultat.andReturn().getResponse().getContentAsByteArray());
    }
}
