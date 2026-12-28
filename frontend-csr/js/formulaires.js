/*
 * Champs de formulaire et envoi vers l'API. La validation reste faite par le serveur :
 * ses messages (fieldErrors) sont affichés sous les champs concernés.
 */
import { html } from "./html.js";
import { LIBELLES, message } from "./composants.js";
import { ErreurApi } from "./api.js";

const etoile = html`<span class="requis" aria-hidden="true"> *</span>`;

export const champ = (nom, libelle, { type = "text", valeur, requis = false, aide } = {}) => html`
    <div class="champ">
        <label for="${nom}">${libelle}${requis && etoile}</label>
        <input type="${type}" id="${nom}" name="${nom}" value="${valeur}" aria-describedby="${nom}-info">
        <div id="${nom}-info"><p class="erreur" data-erreur="${nom}" hidden></p>${aide && html`<p class="aide">${aide}</p>`}</div>
    </div>`;

export const zone = (nom, libelle, { valeur, requis = false, aide } = {}) => html`
    <div class="champ large">
        <label for="${nom}">${libelle}${requis && etoile}</label>
        <textarea id="${nom}" name="${nom}" rows="4" aria-describedby="${nom}-info">${valeur}</textarea>
        <div id="${nom}-info"><p class="erreur" data-erreur="${nom}" hidden></p>${aide && html`<p class="aide">${aide}</p>`}</div>
    </div>`;

/** options : tableau de { valeur, texte } */
export const choix = (nom, libelle, options, { valeur, requis = false } = {}) => html`
    <div class="champ">
        <label for="${nom}">${libelle}${requis && etoile}</label>
        <select id="${nom}" name="${nom}">${options.map((option) =>
            html`<option value="${option.valeur}" ${String(option.valeur) === String(valeur ?? "") && html`selected`}>${option.texte}</option>`)}</select>
        <p class="erreur" data-erreur="${nom}" hidden></p>
    </div>`;

export const optionsLibelles = (codes) => codes.map((code) => ({ valeur: code, texte: LIBELLES[code] }));

/** Champs saisis, avec null pour les champs vides. */
function lireDonnees(formulaire, bouton) {
    const donnees = {};
    for (const [nom, valeur] of new FormData(formulaire, bouton)) {
        donnees[nom] = valeur.trim() === "" ? null : valeur.trim();
    }
    return donnees;
}

function afficherErreurs(formulaire, erreur) {
    formulaire.querySelectorAll("[data-erreur]").forEach((zoneErreur) => {
        const nom = zoneErreur.dataset.erreur;
        const texte = erreur?.champs?.[nom];
        zoneErreur.hidden = !texte;
        zoneErreur.textContent = texte ?? "";
        formulaire.elements[nom]?.setAttribute?.("aria-invalid", texte ? "true" : "false");
    });
    const general = formulaire.querySelector(".erreur-generale");
    const parChamp = Object.keys(erreur?.champs ?? {}).length > 0;
    general.innerHTML = erreur && !parChamp ? message("erreur", erreur.message) : "";
}

/** Appelle action(donnees) à l'envoi du formulaire et affiche les erreurs éventuelles. */
export function gererFormulaire(formulaire, action) {
    formulaire.noValidate = true;
    formulaire.addEventListener("submit", async (evenement) => {
        evenement.preventDefault();
        const donnees = lireDonnees(formulaire, evenement.submitter);
        const boutons = formulaire.querySelectorAll("button");
        boutons.forEach((bouton) => { bouton.disabled = true; });
        afficherErreurs(formulaire, null);
        try {
            await action(donnees);
        } catch (erreur) {
            if (!(erreur instanceof ErreurApi)) {
                throw erreur;
            }
            afficherErreurs(formulaire, erreur);
        } finally {
            boutons.forEach((bouton) => { bouton.disabled = false; });
        }
    });
}
