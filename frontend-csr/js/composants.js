/*
 * Éléments d'interface réutilisés par les vues. Ils utilisent la même feuille de style
 * que les pages Thymeleaf de l'administrateur.
 */
import { html } from "./html.js";

export const LIBELLES = {
    EN_ATTENTE: "En attente", EN_COURS: "En cours", TERMINE: "Terminé",
    A_FAIRE: "À faire", VALIDEE: "Validée", A_REVOIR: "À revoir",
    PLANIFIEE: "Planifiée", REALISEE: "Réalisée", ANNULEE: "Annulée",
    OBSERVATION: "Observation", RECOMMANDATION: "Recommandation",
    CAHIER_DES_CHARGES: "Cahier des charges", RAPPORT_INTERMEDIAIRE: "Rapport intermédiaire",
    RAPPORT_FINAL: "Rapport final", CODE_SOURCE: "Code source", PRESENTATION: "Présentation", AUTRE: "Autre",
};
export const STATUTS_REUNION = ["PLANIFIEE", "REALISEE", "ANNULEE"];
export const TYPES_LIVRABLE = ["CAHIER_DES_CHARGES", "RAPPORT_INTERMEDIAIRE", "RAPPORT_FINAL", "CODE_SOURCE", "PRESENTATION", "AUTRE"];

// ---------------------------------------------------------------- Dates

const FORMATS = {
    court: { day: "numeric", month: "short" },
    moyen: { day: "numeric", month: "short", year: "numeric" },
    long: { day: "numeric", month: "long", year: "numeric" },
    complet: { weekday: "long", day: "numeric", month: "long", year: "numeric", hour: "2-digit", minute: "2-digit" },
    numerique: { day: "2-digit", month: "2-digit", year: "numeric", hour: "2-digit", minute: "2-digit" },
};

/** Accepte « 2026-12-27 » et « 2026-12-27T10:00:00 ». */
export function date(texte, format = "moyen") {
    const valeur = new Date(texte.includes("T") ? texte : `${texte}T00:00`);
    return new Intl.DateTimeFormat("fr-FR", FORMATS[format]).format(valeur);
}

// ---------------------------------------------------------------- Éléments simples

export const icone = (nom) => html`<svg class="icone" aria-hidden="true"><use href="images/icones.svg#${nom}"/></svg>`;

export const badge = (statut) => html`<span class="badge badge-${statut}">${LIBELLES[statut]}</span>`;

export const vide = (titre, texte) => html`<p class="vide"><strong>${titre}</strong>${texte}</p>`;

export const titrePage = (titre, texte, action) => html`
    <div class="titre-page">
        <div><h1>${titre}</h1>${texte && html`<p>${texte}</p>`}</div>
        ${action}
    </div>`;

export const retour = (lien, texte) => html`<a class="retour" href="${lien}">${icone("retour")}${texte}</a>`;

export const message = (type, texte) => html`
    <p class="message message-${type}" role="${type === "erreur" ? "alert" : "status"}">${icone(type)}<span>${texte}</span></p>`;

/** Tableau : colonnes = titres, lignes = morceaux <tr>. */
export const tableau = (colonnes, lignes) => html`
    <table class="tableau">
        <thead><tr>${colonnes.map((colonne) => html`<th>${colonne || html`<span class="lecteur-ecran">Actions</span>`}</th>`)}</tr></thead>
        <tbody>${lignes}</tbody>
    </table>`;

// ---------------------------------------------------------------- Suivi d'un stage

export const parcours = (etapes) => html`
    <ol class="parcours">${etapes.map((etape) => html`
        <li class="${etape.statut}">
            <strong>${etape.titre}</strong><span>${LIBELLES[etape.statut]}</span>
            ${etape.dateEcheance && html`<span>Échéance ${date(etape.dateEcheance, "court")}</span>`}
        </li>`)}
    </ol>`;

/** L'API ne renvoie que le nombre d'étapes validées dans les listes. */
export const miniParcours = (stage) => html`
    <div class="mini-parcours">
        <span aria-hidden="true">${Array.from({ length: stage.etapesTotal }, (_, i) =>
            html`<i class="${i < stage.etapesValidees ? "VALIDEE" : ""}"></i>`)}</span>
        ${stage.etapesValidees} sur ${stage.etapesTotal}
    </div>`;

export const avancement = (stage) => html`
    <div class="jauge">
        <div><strong>${stage.avancementDeclare} %</strong>
            <span class="petit discret">${stage.dateAvancement ? `Déclaré le ${date(stage.dateAvancement, "long")}` : "Pas encore déclaré"}</span></div>
        <div class="jauge-piste"><div style="--part: ${stage.avancementDeclare}%"></div></div>
        ${stage.commentaireAvancement && html`<p class="texte-libre discret">${stage.commentaireAvancement}</p>`}
    </div>`;

export const fiche = (stage) => html`
    <dl class="fiche">
        ${stage.description && html`<div class="large"><dt>Description</dt><dd class="texte-libre">${stage.description}</dd></div>`}
        <div><dt>Période</dt><dd>${date(stage.dateDebut)} au ${date(stage.dateFin)}</dd></div>
        ${stage.technologies && html`<div><dt>Technologies</dt><dd>${stage.technologies}</dd></div>`}
        <div><dt>Entreprise</dt><dd>${stage.entrepriseNom}${stage.entrepriseVille && `, ${stage.entrepriseVille}`}</dd></div>
        ${stage.tuteurEntreprise && html`<div><dt>Tuteur en entreprise</dt><dd>${stage.tuteurEntreprise}</dd></div>`}
    </dl>`;

export const encadrant = (stage, sinon) => (stage.enseignantId
    ? html`<p>${stage.enseignantNomComplet}<br><a href="mailto:${stage.enseignantEmail}">${stage.enseignantEmail}</a></p>`
    : sinon);

const boutonSupprimer = (type, id, question) =>
    html`<button type="button" class="lien-action danger" data-supprimer="/${type}/${id}" data-question="${question}">Supprimer</button>`;

export const listeReunions = (reunions, modifiable = false) => (reunions.length === 0
    ? vide("Aucune réunion", "Les réunions de suivi apparaîtront ici.")
    : html`<ul class="liste">${reunions.map((reunion) => html`
        <li>
            <div class="liste-ligne">
                <div><h3>${reunion.sujet}</h3>
                    <p class="petit discret">${date(reunion.dateReunion, "complet")}${reunion.lieuOuLien && ` · ${reunion.lieuOuLien}`}</p></div>
                ${badge(reunion.statut)}
            </div>
            ${reunion.compteRendu && html`<p class="texte-libre">${reunion.compteRendu}</p>`}
            ${modifiable && html`<div class="actions">
                <a class="lien-action" href="#/reunions/${reunion.id}/modifier">Modifier</a>
                ${boutonSupprimer("reunions", reunion.id, `La réunion « ${reunion.sujet} » sera supprimée définitivement.`)}
            </div>`}
        </li>`)}</ul>`);

export const listeObservations = (observations, modifiable = false) => (observations.length === 0
    ? vide("Aucune observation", "Les observations et recommandations de l'encadrant apparaîtront ici.")
    : html`<ul class="liste">${observations.map((observation) => html`
        <li>
            <div class="liste-ligne">
                <p class="petit discret">${observation.auteurNomComplet}, le ${date(observation.dateCreation, "long")}</p>
                ${badge(observation.type)}
            </div>
            <p class="texte-libre">${observation.contenu}</p>
            ${modifiable && html`<div class="actions">${boutonSupprimer("observations", observation.id, "Ce message ne sera plus visible par l'étudiant.")}</div>`}
        </li>`)}</ul>`);

export const listeLivrables = (livrables, modifiable = false) => (livrables.length === 0
    ? vide("Aucun livrable", "Les livrables déposés par l'étudiant apparaîtront ici.")
    : html`<ul class="liste">${livrables.map((livrable) => html`
        <li>
            <div class="liste-ligne">
                <div><h3>${livrable.titre}</h3><p class="petit discret">Déposé le ${date(livrable.dateDepot, "long")}</p></div>
                <span class="badge">${LIBELLES[livrable.type]}</span>
            </div>
            ${livrable.description && html`<p class="texte-libre">${livrable.description}</p>`}
            ${(livrable.urlLien || modifiable) && html`<div class="actions">
                ${livrable.urlLien && html`<a class="lien-action" href="${livrable.urlLien}" target="_blank" rel="noopener noreferrer">Ouvrir le lien<span class="lecteur-ecran"> (nouvel onglet)</span></a>`}
                ${modifiable && boutonSupprimer("livrables", livrable.id, `Le livrable « ${livrable.titre} » sera supprimé définitivement.`)}
            </div>`}
        </li>`)}</ul>`);
