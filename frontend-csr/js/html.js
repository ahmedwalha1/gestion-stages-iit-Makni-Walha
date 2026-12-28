/*
 * Construction de HTML sans risque d'injection.
 *
 *   html`<p>${texte}</p>` échappe automatiquement chaque valeur insérée,
 *   sauf les morceaux déjà produits par html`...` et les tableaux de ces morceaux.
 */

class Morceau {
    constructor(texte) {
        this.texte = texte;
    }

    toString() {
        return this.texte;
    }
}

const CARACTERES = { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" };

function convertir(valeur) {
    if (valeur === null || valeur === undefined || valeur === false) {
        return "";
    }
    if (valeur instanceof Morceau) {
        return valeur.texte;
    }
    if (Array.isArray(valeur)) {
        return valeur.map(convertir).join("");
    }
    return String(valeur).replace(/[&<>"']/g, (caractere) => CARACTERES[caractere]);
}

export function html(textes, ...valeurs) {
    let resultat = textes[0];
    valeurs.forEach((valeur, i) => {
        resultat += convertir(valeur) + textes[i + 1];
    });
    return new Morceau(resultat);
}
