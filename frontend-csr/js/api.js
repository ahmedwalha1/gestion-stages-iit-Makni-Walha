/*
 * Communication avec l'API REST : session (jeton JWT) et appels HTTP.
 */

const CLE_SESSION = "suivi-stages-session";

/** Erreur renvoyée par l'API, avec le détail par champ pour les formulaires. */
export class ErreurApi extends Error {
    constructor(statut, message, champs = {}) {
        super(message);
        this.statut = statut;
        this.champs = champs;
    }
}

// ---------------------------------------------------------------- Session
// sessionStorage : le jeton disparaît à la fermeture de l'onglet.

export function lireSession() {
    const texte = sessionStorage.getItem(CLE_SESSION);
    return texte ? JSON.parse(texte) : null;
}

export async function connecter(email, motDePasse) {
    const reponse = await api.post("/auth/login", { email, motDePasse });
    const session = {
        jeton: reponse.token,
        email: reponse.user.email,
        prenom: reponse.user.prenom,
        nomComplet: `${reponse.user.prenom} ${reponse.user.nom}`,
        role: reponse.user.roles[0].replace("ROLE_", ""),
    };
    sessionStorage.setItem(CLE_SESSION, JSON.stringify(session));
}

export function fermerSession() {
    sessionStorage.removeItem(CLE_SESSION);
}

// ---------------------------------------------------------------- Appels HTTP

async function appeler(methode, chemin, corps) {
    const session = lireSession();
    const entetes = { Accept: "application/json" };
    if (session) {
        entetes.Authorization = `Bearer ${session.jeton}`;
    }
    if (corps !== undefined) {
        entetes["Content-Type"] = "application/json";
    }

    let reponse;
    try {
        reponse = await fetch(window.API_BASE_URL + chemin, {
            method: methode,
            headers: entetes,
            body: corps === undefined ? undefined : JSON.stringify(corps),
        });
    } catch {
        throw new ErreurApi(0, "Le serveur ne répond pas. Vérifiez que l'application Spring Boot est démarrée.");
    }

    if (reponse.status === 204) {
        return null;
    }
    const donnees = await reponse.json().catch(() => null);
    if (!reponse.ok) {
        throw new ErreurApi(reponse.status, donnees?.message ?? "La demande a échoué", donnees?.fieldErrors);
    }
    return donnees;
}

export const api = {
    get: (chemin) => appeler("GET", chemin),
    post: (chemin, corps) => appeler("POST", chemin, corps),
    put: (chemin, corps) => appeler("PUT", chemin, corps),
    patch: (chemin, corps) => appeler("PATCH", chemin, corps),
    delete: (chemin) => appeler("DELETE", chemin),
};
