/*
 * Point d'entrée : choisit la vue selon l'adresse (#/...) et le rôle connecté.
 */
import { ErreurApi, api, connecter, fermerSession, lireSession } from "./api.js";
import { html } from "./html.js";
import { icone, message, titrePage } from "./composants.js";
import { gererFormulaire } from "./formulaires.js";
import * as enseignant from "./vues/enseignant.js";
import * as etudiant from "./vues/etudiant.js";

// L'administrateur n'a pas d'espace ici : il utilise les pages Thymeleaf (SSR)
const ESPACES = {
    ENSEIGNANT: { nom: "Espace enseignant", menu: enseignant.menu, routes: enseignant.routes },
    ETUDIANT: { nom: "Espace étudiant", menu: etudiant.menu, routes: etudiant.routes },
};

const racine = document.querySelector("#application");
let messageEnAttente = null;
let navigation = 0;

// ---------------------------------------------------------------- Outils fournis aux vues

/** Change de page (ou recharge la page courante) en affichant un message de succès. */
function aller(route, texte) {
    messageEnAttente = texte ? message("succes", texte) : null;
    if (location.hash === `#${route}`) {
        afficherPage();
    } else {
        location.hash = route;
    }
}

function confirmer(question) {
    const dialogue = document.querySelector("#confirmation");
    dialogue.querySelector("p").textContent = question;
    dialogue.returnValue = "";
    dialogue.showModal();
    return new Promise((resoudre) => {
        dialogue.addEventListener("close", () => resoudre(dialogue.returnValue === "supprimer"), { once: true });
    });
}

// ---------------------------------------------------------------- Routage

/** Compare « /stages/12/modifier » au modèle « /stages/:id/modifier ». */
function comparer(modele, chemin) {
    const attendus = modele.split("/");
    const recus = chemin.split("/");
    if (attendus.length !== recus.length) {
        return null;
    }
    const parametres = {};
    for (let i = 0; i < attendus.length; i++) {
        if (attendus[i].startsWith(":")) {
            parametres[attendus[i].slice(1)] = recus[i];
        } else if (attendus[i] !== recus[i]) {
            return null;
        }
    }
    return parametres;
}

function trouverRoute(routes, chemin) {
    for (const route of routes) {
        const parametres = comparer(route.chemin, chemin);
        if (parametres) {
            return { ...route, parametres };
        }
    }
    return null;
}

async function afficherPage() {
    const numero = ++navigation;
    const session = lireSession();
    const espace = ESPACES[session?.role];
    if (!espace) {
        fermerSession();
        afficherConnexion();
        return;
    }

    const chemin = location.hash.slice(1) || espace.menu[0].chemin;
    const route = trouverRoute(espace.routes, chemin);
    const page = document.createElement("div");
    document.querySelector("#contenu")?.setAttribute("aria-busy", "true");

    try {
        if (route) {
            await route.vue(page, { ...route.parametres, session, aller });
        } else {
            page.innerHTML = titrePage("Page introuvable", "Cette page n'existe pas dans votre espace.");
        }
    } catch (erreur) {
        if (erreur instanceof ErreurApi && erreur.statut === 401) {
            fermerSession();
            messageEnAttente = message("erreur", "Votre session a expiré. Reconnectez-vous.");
            afficherPage();
            return;
        }
        console.error(erreur);
        const texte = erreur instanceof ErreurApi ? erreur.message : "Une erreur est survenue dans la page.";
        page.innerHTML = titrePage("Affichage impossible") + message("erreur", texte);
    }

    // L'utilisateur a pu changer de page pendant le chargement
    if (numero === navigation) {
        afficherStructure(session, espace, route?.menu, page);
    }
}

// ---------------------------------------------------------------- Structure et connexion

function afficherStructure(session, espace, menuActif, page) {
    racine.innerHTML = html`
        <div class="application">
            <aside class="menu" id="menu">
                <a class="marque" href="#${espace.menu[0].chemin}"><img src="images/logo.svg" alt="">
                    <span>Suivi des stages<small>${espace.nom}</small></span></a>
                <nav aria-label="Menu principal"><ul>${espace.menu.map((lien) => html`
                    <li><a href="#${lien.chemin}" ${lien.chemin === menuActif && html`aria-current="page"`}>${icone(lien.icone)} ${lien.texte}</a></li>`)}
                </ul></nav>
            </aside>
            <div class="voile"></div>
            <div>
                <header class="entete">
                    <button type="button" class="bouton bouton-petit ouvrir-menu" aria-controls="menu" aria-expanded="false">${icone("menu")} Menu</button>
                    <p class="compte">${session.nomComplet}<span>${session.email}</span></p>
                    <button type="button" class="bouton bouton-petit" id="deconnexion">${icone("deconnexion")} Déconnexion</button>
                </header>
                <main class="contenu" id="contenu">${messageEnAttente}</main>
            </div>
        </div>`;
    messageEnAttente = null;
    document.querySelector("#contenu").append(page);
    document.title = `${page.querySelector("h1")?.textContent ?? "Accueil"} - Suivi des stages`;
    document.body.classList.remove("menu-ouvert");
    window.scrollTo(0, 0);

    const boutonMenu = racine.querySelector(".ouvrir-menu");
    const basculer = (ouvert) => {
        document.body.classList.toggle("menu-ouvert", ouvert);
        boutonMenu.setAttribute("aria-expanded", String(ouvert));
    };
    boutonMenu.addEventListener("click", () => basculer(true));
    racine.querySelector(".voile").addEventListener("click", () => basculer(false));
    racine.querySelector("#deconnexion").addEventListener("click", () => {
        fermerSession();
        messageEnAttente = message("succes", "Vous êtes déconnecté.");
        history.replaceState(null, "", location.pathname);
        afficherPage();
    });
}

function afficherConnexion() {
    document.title = "Connexion - Suivi des stages";
    racine.innerHTML = html`
        <main class="connexion">
            <section class="connexion-presentation">
                <p class="marque"><img src="images/logo.svg" alt=""> Suivi des stages</p>
                <div>
                    <h2>Chaque stage avance en cinq étapes</h2>
                    <ol><li>Cahier des charges</li><li>Conception</li><li>Réalisation</li><li>Rapport</li><li>Présentation</li></ol>
                </div>
                <p class="petit">Institut International de Technologie, Sfax</p>
            </section>
            <section class="connexion-formulaire"><div>
                <h1>Connexion</h1>
                <p class="discret">Espace des enseignants et des étudiants.</p>
                ${messageEnAttente}
                <form class="formulaire">
                    <div class="erreur-generale"></div>
                    <div class="champ"><label for="email">Adresse email</label>
                        <input type="email" id="email" name="email" autocomplete="username" autofocus>
                        <p class="erreur" data-erreur="email" hidden></p></div>
                    <div class="champ"><label for="motDePasse">Mot de passe</label>
                        <input type="password" id="motDePasse" name="motDePasse" autocomplete="current-password">
                        <p class="erreur" data-erreur="motDePasse" hidden></p></div>
                    <button class="bouton bouton-principal">Se connecter</button>
                </form>
                <p class="autre-espace">Administrateur ? <a href="${window.ADRESSE_ADMINISTRATION}">Ouvrir l'administration</a></p>
            </div></section>
        </main>`;
    messageEnAttente = null;
    gererFormulaire(racine.querySelector("form"), async (donnees) => {
        await connecter(donnees.email, donnees.motDePasse);
        const espace = ESPACES[lireSession().role];
        if (!espace) {
            fermerSession();
            throw new ErreurApi(403, `L'espace administrateur est à l'adresse ${window.ADRESSE_ADMINISTRATION}`);
        }
        aller(espace.menu[0].chemin);
    });
}

// ---------------------------------------------------------------- Démarrage

// Un seul écouteur pour tous les boutons « Supprimer » (attribut data-supprimer)
racine.addEventListener("click", async (evenement) => {
    const bouton = evenement.target.closest("[data-supprimer]");
    if (!bouton || !(await confirmer(bouton.dataset.question))) {
        return;
    }
    const pageCourante = location.hash.slice(1);
    try {
        await api.delete(bouton.dataset.supprimer);
        aller(pageCourante, "Suppression effectuée");
    } catch (erreur) {
        messageEnAttente = message("erreur", erreur.message);
        afficherPage();
    }
});

window.addEventListener("hashchange", afficherPage);
afficherPage();
