/*
 * Vues de l'enseignant encadrant.
 */
import { api } from "../api.js";
import { html } from "../html.js";
import {
    LIBELLES, STATUTS_REUNION, avancement, badge, date, fiche, listeLivrables, listeObservations, listeReunions,
    miniParcours, parcours, retour, tableau, titrePage, vide,
} from "../composants.js";
import { champ, choix, gererFormulaire, optionsLibelles, zone } from "../formulaires.js";

export const menu = [
    { chemin: "/tableau-de-bord", icone: "accueil", texte: "Tableau de bord" },
    { chemin: "/mes-etudiants", icone: "etudiants", texte: "Mes étudiants" },
    { chemin: "/reunions", icone: "reunions", texte: "Réunions" },
];

const aucunEtudiant = vide("Aucun étudiant affecté", "L'administration affecte les étudiants aux enseignants.");

async function tableauDeBord(page, { session }) {
    const [stages, reunions] = await Promise.all([api.get("/stages/mes-etudiants"), api.get("/reunions/prochaines")]);
    page.innerHTML = html`
        ${titrePage(`Bonjour ${session.prenom}`, stages.length === 0
            ? "Aucun étudiant ne vous est affecté pour le moment."
            : `Vous encadrez ${stages.length} ${stages.length > 1 ? "étudiants" : "étudiant"}.`)}
        <div class="colonnes">
            <section class="bloc">
                <header><h2>Progression des étudiants</h2><a class="lien-action" href="#/mes-etudiants">Tous mes étudiants</a></header>
                ${stages.length === 0 ? aucunEtudiant
                    : tableau(["Étudiant", "Avancement déclaré", "Étapes validées"], stages.map((stage) => html`<tr>
                        <td><a href="#/suivi/${stage.id}"><strong>${stage.etudiantNomComplet}</strong></a><small>${stage.titre}</small></td>
                        <td data-label="Avancement" class="nombre">${stage.avancementDeclare} %</td>
                        <td data-label="Validées">${miniParcours(stage)}</td></tr>`))}
            </section>
            <section class="bloc">
                <header><h2>Prochaines réunions</h2><a class="lien-action" href="#/reunions">Toutes les réunions</a></header>
                ${reunions.length === 0 ? vide("Aucune réunion à venir", "Planifiez-en une depuis la fiche d'un étudiant.")
                    : html`<ul class="liste">${reunions.map((reunion) => html`<li>
                        <p class="petit discret">${date(reunion.dateReunion, "complet")}</p>
                        <h3><a href="#/suivi/${reunion.stageId}/reunions">${reunion.sujet}</a></h3>
                        <p class="petit discret">${reunion.etudiantNomComplet}${reunion.lieuOuLien && ` · ${reunion.lieuOuLien}`}</p></li>`)}</ul>`}
            </section>
        </div>`;
}

async function mesEtudiants(page) {
    const stages = await api.get("/stages/mes-etudiants");
    page.innerHTML = html`
        ${titrePage("Mes étudiants", "Ouvrez un étudiant pour valider ses étapes, planifier une réunion ou ajouter une observation.")}
        <section class="bloc">${stages.length === 0 ? aucunEtudiant
            : tableau(["Étudiant", "Stage", "Avancement déclaré", "Étapes validées", "Statut"], stages.map((stage) => html`<tr>
                <td><a href="#/suivi/${stage.id}"><strong>${stage.etudiantNomComplet}</strong></a><small>${stage.etudiantEmail}</small></td>
                <td data-label="Stage">${stage.titre}<small>${stage.entrepriseNom}</small></td>
                <td data-label="Avancement" class="nombre">${stage.avancementDeclare} %</td>
                <td data-label="Validées">${miniParcours(stage)}</td>
                <td data-label="Statut">${badge(stage.statut)}</td></tr>`))}
        </section>`;
}

// ---------------------------------------------------------------- Suivi d'un stage

function entete(stage, rubrique) {
    const lien = (code, chemin, texte) =>
        html`<a href="#/suivi/${stage.id}${chemin}" ${code === rubrique && html`aria-current="page"`}>${texte}</a>`;
    return html`
        ${retour("#/mes-etudiants", "Mes étudiants")}
        ${titrePage(stage.etudiantNomComplet, `${stage.titre}, ${stage.entrepriseNom}`, badge(stage.statut))}
        <nav class="rubriques" aria-label="Suivi du stage">
            ${lien("etapes", "", "Étapes")}
            ${lien("reunions", "/reunions", "Réunions")}
            ${lien("observations", "/observations", "Observations et recommandations")}
            ${lien("livrables", "/livrables", "Livrables")}
        </nav>`;
}

async function etapes(page, { id, aller }) {
    const [stage, liste] = await Promise.all([api.get(`/stages/${id}`), api.get(`/stages/${id}/etapes`)]);
    const prochaine = liste.find((etape) => etape.statut !== "VALIDEE");
    page.innerHTML = html`
        ${entete(stage, "etapes")}
        <div class="pile">
            <section class="bloc"><div class="bloc-corps">${parcours(liste)}</div></section>
            <div class="colonnes">
                <section class="bloc"><header><h2>Validation des étapes</h2></header>
                    <ul class="liste">${liste.map((etape) => html`<li>
                        <div class="liste-ligne">
                            <div><h3>${etape.ordre}. ${etape.titre}</h3><p class="petit discret">${etape.description}</p></div>
                            ${badge(etape.statut)}
                        </div>
                        ${etape.commentaireValidation && html`<p class="texte-libre">${etape.commentaireValidation}</p>`}
                        <details ${etape === prochaine && html`open`}>
                            <summary>${etape.statut === "A_FAIRE" ? "Évaluer cette étape" : "Modifier la décision"}</summary>
                            <form class="formulaire" data-etape="${etape.id}" data-titre="${etape.titre}">
                                <div class="erreur-generale"></div>
                                <div class="champ"><label for="commentaire-${etape.id}">Commentaire pour l'étudiant</label>
                                    <textarea id="commentaire-${etape.id}" name="commentaire" rows="3">${etape.commentaireValidation}</textarea>
                                    <p class="erreur" data-erreur="commentaire" hidden></p></div>
                                <div class="actions">
                                    <button class="bouton bouton-principal" name="statut" value="VALIDEE">Valider l'étape</button>
                                    <button class="bouton" name="statut" value="A_REVOIR">Demander une reprise</button>
                                </div>
                            </form>
                        </details></li>`)}
                    </ul></section>
                <div class="pile">
                    <section class="bloc"><header><h2>Avancement déclaré par l'étudiant</h2></header>
                        <div class="bloc-corps">${avancement(stage)}</div></section>
                    <section class="bloc"><header><h2>Informations du stage</h2></header><div class="bloc-corps">${fiche(stage)}</div></section>
                </div>
            </div>
        </div>`;
    page.querySelectorAll("form").forEach((formulaire) => gererFormulaire(formulaire, async (donnees) => {
        await api.patch(`/etapes/${formulaire.dataset.etape}/validation`, donnees);
        aller(`/suivi/${id}`, donnees.statut === "VALIDEE"
            ? `Étape « ${formulaire.dataset.titre} » validée`
            : `Étape « ${formulaire.dataset.titre} » renvoyée à l'étudiant`);
    }));
}

const champsReunion = (reunion) => html`
    ${champ("sujet", "Sujet", { valeur: reunion?.sujet, requis: true })}
    ${champ("dateReunion", "Date et heure", { type: "datetime-local", valeur: reunion?.dateReunion.slice(0, 16), requis: true })}
    ${champ("lieuOuLien", "Lieu ou lien de visioconférence", { valeur: reunion?.lieuOuLien })}
    ${choix("statut", "Statut", optionsLibelles(STATUTS_REUNION), { valeur: reunion?.statut ?? "PLANIFIEE", requis: true })}
    ${zone("compteRendu", "Compte-rendu", { valeur: reunion?.compteRendu, aide: "À compléter après la réunion. Visible par l'étudiant." })}`;

async function reunionsStage(page, { id, aller }) {
    const [stage, reunions] = await Promise.all([api.get(`/stages/${id}`), api.get(`/stages/${id}/reunions`)]);
    page.innerHTML = html`
        ${entete(stage, "reunions")}
        <div class="colonnes">
            <section class="bloc"><header><h2>Réunions de suivi</h2></header>${listeReunions(reunions, true)}</section>
            <form class="bloc"><header><h2>Planifier une réunion</h2></header>
                <div class="bloc-corps formulaire"><div class="erreur-generale"></div>${champsReunion()}
                    <button class="bouton bouton-principal">Enregistrer la réunion</button></div></form>
        </div>`;
    gererFormulaire(page.querySelector("form"), async (donnees) => {
        await api.post(`/stages/${id}/reunions`, donnees);
        aller(`/suivi/${id}/reunions`, "Réunion enregistrée");
    });
}

async function modifierReunion(page, { id, aller }) {
    const reunion = (await api.get("/reunions")).find((element) => String(element.id) === id);
    if (!reunion) {
        page.innerHTML = titrePage("Réunion introuvable", "Elle a peut-être été supprimée.");
        return;
    }
    const liste = `/suivi/${reunion.stageId}/reunions`;
    page.innerHTML = html`
        ${retour(`#${liste}`, `Réunions de ${reunion.etudiantNomComplet}`)}
        ${titrePage("Modifier la réunion")}
        <form class="bloc"><div class="bloc-corps formulaire"><div class="erreur-generale"></div>${champsReunion(reunion)}
            <div class="formulaire-pied"><button class="bouton bouton-principal">Enregistrer</button>
                <a class="bouton" href="#${liste}">Annuler</a></div></div></form>`;
    gererFormulaire(page.querySelector("form"), async (donnees) => {
        await api.put(`/reunions/${id}`, donnees);
        aller(liste, "Réunion modifiée");
    });
}

async function toutesLesReunions(page) {
    const reunions = await api.get("/reunions");
    page.innerHTML = html`
        ${titrePage("Réunions de suivi", "Pour planifier une réunion, ouvrez la fiche de l'étudiant concerné.",
            html`<a class="bouton bouton-principal" href="#/mes-etudiants">Choisir un étudiant</a>`)}
        <section class="bloc">${reunions.length === 0 ? vide("Aucune réunion", "Vos réunions avec les étudiants apparaîtront ici.")
            : tableau(["Réunion", "Date", "Étudiant", "Statut", ""], reunions.map((reunion) => html`<tr>
                <td><strong>${reunion.sujet}</strong>${reunion.lieuOuLien && html`<small>${reunion.lieuOuLien}</small>`}</td>
                <td data-label="Date" class="nombre">${date(reunion.dateReunion, "numerique")}</td>
                <td data-label="Étudiant"><a href="#/suivi/${reunion.stageId}/reunions">${reunion.etudiantNomComplet}</a></td>
                <td data-label="Statut">${badge(reunion.statut)}</td>
                <td class="cellule-actions"><div class="actions"><a class="lien-action" href="#/reunions/${reunion.id}/modifier">Modifier</a></div></td></tr>`))}
        </section>`;
}

async function observationsStage(page, { id, aller }) {
    const [stage, observations] = await Promise.all([api.get(`/stages/${id}`), api.get(`/stages/${id}/observations`)]);
    page.innerHTML = html`
        ${entete(stage, "observations")}
        <div class="colonnes">
            <section class="bloc"><header><h2>Messages transmis à l'étudiant</h2></header>${listeObservations(observations, true)}</section>
            <form class="bloc"><header><h2>Ajouter un message</h2></header>
                <div class="bloc-corps formulaire">
                    <div class="erreur-generale"></div>
                    <fieldset class="champ"><legend>Type</legend><div class="options">
                        <label class="option"><input type="radio" name="type" value="OBSERVATION" checked> Observation</label>
                        <label class="option"><input type="radio" name="type" value="RECOMMANDATION"> Recommandation</label></div></fieldset>
                    ${zone("contenu", "Contenu", { requis: true, aide: "Une observation décrit un constat ; une recommandation propose une action." })}
                    <button class="bouton bouton-principal">Ajouter</button>
                </div></form>
        </div>`;
    gererFormulaire(page.querySelector("form"), async (donnees) => {
        await api.post(`/stages/${id}/observations`, donnees);
        aller(`/suivi/${id}/observations`, `${LIBELLES[donnees.type]} ajoutée`);
    });
}

async function livrablesStage(page, { id }) {
    const [stage, livrables] = await Promise.all([api.get(`/stages/${id}`), api.get(`/stages/${id}/livrables`)]);
    page.innerHTML = html`${entete(stage, "livrables")}
        <section class="bloc"><header><h2>Livrables déposés par l'étudiant</h2></header>${listeLivrables(livrables)}</section>`;
}

export const routes = [
    { chemin: "/tableau-de-bord", vue: tableauDeBord, menu: "/tableau-de-bord" },
    { chemin: "/mes-etudiants", vue: mesEtudiants, menu: "/mes-etudiants" },
    { chemin: "/suivi/:id", vue: etapes, menu: "/mes-etudiants" },
    { chemin: "/suivi/:id/reunions", vue: reunionsStage, menu: "/mes-etudiants" },
    { chemin: "/suivi/:id/observations", vue: observationsStage, menu: "/mes-etudiants" },
    { chemin: "/suivi/:id/livrables", vue: livrablesStage, menu: "/mes-etudiants" },
    { chemin: "/reunions", vue: toutesLesReunions, menu: "/reunions" },
    { chemin: "/reunions/:id/modifier", vue: modifierReunion, menu: "/reunions" },
];
