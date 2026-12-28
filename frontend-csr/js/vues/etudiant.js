/*
 * Vues de l'étudiant.
 */
import { ErreurApi, api } from "../api.js";
import { html } from "../html.js";
import {
    TYPES_LIVRABLE, avancement, badge, date, encadrant, fiche, listeLivrables, listeObservations, listeReunions,
    parcours, titrePage, vide,
} from "../composants.js";
import { champ, choix, gererFormulaire, optionsLibelles, zone } from "../formulaires.js";

export const menu = [
    { chemin: "/mon-stage", icone: "stages", texte: "Mon stage" },
    { chemin: "/avancement", icone: "avancement", texte: "Avancement" },
    { chemin: "/livrables", icone: "livrables", texte: "Livrables" },
    { chemin: "/observations", icone: "observations", texte: "Observations" },
    { chemin: "/reunions", icone: "reunions", texte: "Réunions" },
];

/** Charge le stage de l'étudiant avant la vue, ou explique qu'il n'en a pas encore. */
function avecStage(vue) {
    return async (page, contexte) => {
        let stage;
        try {
            stage = await api.get("/stages/mon-stage");
        } catch (erreur) {
            if (!(erreur instanceof ErreurApi) || erreur.statut !== 404) {
                throw erreur;
            }
            page.innerHTML = html`${titrePage("Mon stage")}
                <section class="bloc">${vide("Aucun stage n'est encore enregistré",
                    "L'administration doit créer votre stage. Vous pourrez ensuite déclarer votre avancement et déposer vos livrables ici.")}</section>`;
            return;
        }
        await vue(page, stage, contexte);
    };
}

async function monStage(page, stage) {
    const etapes = await api.get(`/stages/${stage.id}/etapes`);
    page.innerHTML = html`
        ${titrePage(stage.titre, `${stage.entrepriseNom}, du ${date(stage.dateDebut, "long")} au ${date(stage.dateFin, "long")}`, badge(stage.statut))}
        <div class="pile">
            <section class="bloc">
                <header><h2>Étapes de progression</h2><p>Chaque étape est validée par votre enseignant encadrant.</p></header>
                <div class="bloc-corps">${parcours(etapes)}</div>
                <ul class="liste">${etapes.filter((etape) => etape.commentaireValidation).map((etape) => html`
                    <li><h3>Commentaire de l'encadrant : ${etape.titre}</h3><p class="discret">${etape.commentaireValidation}</p></li>`)}</ul>
            </section>
            <div class="colonnes">
                <section class="bloc"><header><h2>Informations</h2></header><div class="bloc-corps">${fiche(stage)}</div></section>
                <div class="pile">
                    <section class="bloc"><header><h2>Mon avancement</h2><a class="lien-action" href="#/avancement">Mettre à jour</a></header>
                        <div class="bloc-corps">${avancement(stage)}</div></section>
                    <section class="bloc"><header><h2>Enseignant encadrant</h2></header>
                        <div class="bloc-corps">${encadrant(stage,
                            html`<p class="discret">L'administration n'a pas encore affecté d'enseignant à votre stage.</p>`)}</div></section>
                </div>
            </div>
        </div>`;
}

async function declarerAvancement(page, stage, { aller }) {
    page.innerHTML = html`
        ${titrePage("Déclarer mon avancement", "Votre estimation est visible par votre encadrant. Elle ne remplace pas la validation des étapes.")}
        <div class="colonnes">
            <form class="bloc"><div class="bloc-corps formulaire">
                <div class="erreur-generale"></div>
                <div class="champ">
                    <label for="pourcentage">Pourcentage réalisé<span class="requis" aria-hidden="true"> *</span></label>
                    <div class="curseur">
                        <input type="range" id="curseur-avancement" min="0" max="100" step="5" aria-label="Curseur d'avancement" value="${stage.avancementDeclare}">
                        <input type="number" id="pourcentage" name="pourcentage" min="0" max="100" value="${stage.avancementDeclare}">
                    </div>
                    <p class="erreur" data-erreur="pourcentage" hidden></p>
                </div>
                ${zone("commentaire", "Travail réalisé", { valeur: stage.commentaireAvancement,
                    aide: "Ce qui est terminé, ce qui reste à faire, les difficultés rencontrées." })}
                <div class="formulaire-pied"><button class="bouton bouton-principal">Enregistrer mon avancement</button></div>
            </div></form>
            <section class="bloc"><header><h2>Dernière déclaration</h2></header><div class="bloc-corps">${avancement(stage)}</div></section>
        </div>`;
    const curseur = page.querySelector("#curseur-avancement");
    const pourcentage = page.querySelector("#pourcentage");
    curseur.addEventListener("input", () => { pourcentage.value = curseur.value; });
    pourcentage.addEventListener("input", () => { curseur.value = pourcentage.value; });
    gererFormulaire(page.querySelector("form"), async (donnees) => {
        await api.patch(`/stages/${stage.id}/avancement`, donnees);
        aller("/avancement", `Avancement déclaré : ${donnees.pourcentage} %`);
    });
}

async function livrables(page, stage, { aller }) {
    const liste = await api.get(`/stages/${stage.id}/livrables`);
    page.innerHTML = html`
        ${titrePage("Mes livrables", "Déposez une description ou un lien vers le document (dépôt de code, espace partagé…).")}
        <div class="colonnes">
            <section class="bloc"><header><h2>Livrables déposés</h2></header>${listeLivrables(liste, true)}</section>
            <form class="bloc"><header><h2>Déposer un livrable</h2></header>
                <div class="bloc-corps formulaire">
                    <div class="erreur-generale"></div>
                    ${champ("titre", "Titre", { requis: true })}
                    ${choix("type", "Type", optionsLibelles(TYPES_LIVRABLE), { valeur: "AUTRE", requis: true })}
                    ${champ("urlLien", "Lien", { type: "url", aide: "Commence par https://" })}
                    ${zone("description", "Description", { aide: "Obligatoire si vous n'indiquez pas de lien." })}
                    <button class="bouton bouton-principal">Déposer le livrable</button>
                </div></form>
        </div>`;
    gererFormulaire(page.querySelector("form"), async (donnees) => {
        await api.post(`/stages/${stage.id}/livrables`, donnees);
        aller("/livrables", "Livrable déposé");
    });
}

async function observations(page, stage) {
    const liste = await api.get(`/stages/${stage.id}/observations`);
    page.innerHTML = html`
        ${titrePage("Observations et recommandations", "Messages de votre enseignant encadrant, du plus récent au plus ancien.")}
        <section class="bloc">${listeObservations(liste)}</section>`;
}

async function reunions(page, stage) {
    const liste = await api.get(`/stages/${stage.id}/reunions`);
    page.innerHTML = html`
        ${titrePage("Réunions de suivi", "Planifiées par votre enseignant encadrant.")}
        <section class="bloc">${listeReunions(liste)}</section>`;
}

export const routes = [
    { chemin: "/mon-stage", vue: avecStage(monStage), menu: "/mon-stage" },
    { chemin: "/avancement", vue: avecStage(declarerAvancement), menu: "/avancement" },
    { chemin: "/livrables", vue: avecStage(livrables), menu: "/livrables" },
    { chemin: "/observations", vue: avecStage(observations), menu: "/observations" },
    { chemin: "/reunions", vue: avecStage(reunions), menu: "/reunions" },
];
