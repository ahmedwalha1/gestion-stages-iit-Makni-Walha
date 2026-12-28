/*
 * Petites améliorations des pages SSR. Sans JavaScript, tout reste utilisable :
 * les formulaires sont envoyés directement et le serveur contrôle les données.
 */

// Menu latéral sur petit écran
const boutonMenu = document.querySelector(".ouvrir-menu");
const voile = document.querySelector(".voile");

function basculerMenu(ouvert) {
    document.body.classList.toggle("menu-ouvert", ouvert);
    boutonMenu.setAttribute("aria-expanded", String(ouvert));
}

if (boutonMenu) {
    boutonMenu.addEventListener("click", () => basculerMenu(!document.body.classList.contains("menu-ouvert")));
    voile.addEventListener("click", () => basculerMenu(false));
    document.addEventListener("keydown", (evenement) => {
        if (evenement.key === "Escape") {
            basculerMenu(false);
        }
    });
}

// Confirmation avant suppression : <form data-confirmation="Texte à afficher">
const dialogue = document.querySelector("#confirmation");
let formulaireEnAttente = null;

document.querySelectorAll("form[data-confirmation]").forEach((formulaire) => {
    formulaire.addEventListener("submit", (evenement) => {
        if (formulaire === formulaireEnAttente) {
            return;
        }
        evenement.preventDefault();
        dialogue.querySelector("p").textContent = formulaire.dataset.confirmation;
        formulaireEnAttente = formulaire;
        dialogue.showModal();
    });
});

if (dialogue) {
    dialogue.addEventListener("close", () => {
        const formulaire = formulaireEnAttente;
        if (dialogue.returnValue === "supprimer" && formulaire) {
            formulaire.requestSubmit();
        }
        dialogue.returnValue = "";
        formulaireEnAttente = null;
    });
}
