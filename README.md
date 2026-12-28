# Gestion des stages et du suivi des étudiants

Mini-projet Spring Boot, module « Architectures logicielles évoluées : Framework Spring », Institut International de Technologie (IIT), 2026-2027.

L'application suit chaque stage en cinq étapes : cahier des charges, conception, réalisation, rapport, présentation.

| Rôle | Fonctionnalités |
|---|---|
| Administrateur | Gérer les étudiants, les enseignants, les entreprises et les stages ; affecter un enseignant à un étudiant ; consulter les stages et leurs statistiques |
| Enseignant | Consulter ses étudiants ; gérer les réunions de suivi ; ajouter des observations et des recommandations ; valider les étapes |
| Étudiant | Consulter son stage, ses observations et ses réunions ; déclarer son avancement ; déposer des livrables (description ou lien) |

Chaque rôle a son interface :

| Interface | Pour qui | Fonctionnement |
|---|---|---|
| **SSR**, http://localhost:8081 | Administrateur | Pages Thymeleaf produites par le serveur, connexion par session |
| **CSR**, http://localhost:3000 | Enseignant et étudiant | JavaScript sans framework, qui appelle l'API REST avec un jeton JWT |

Un compte qui se connecte sur la mauvaise interface est orienté vers l'autre.

## Lancer avec IntelliJ IDEA (Windows)

Il faut le JDK 21 et un serveur MySQL ou MariaDB sur le port 3306, par exemple celui de XAMPP.

1. Démarrez **MySQL** dans le panneau XAMPP. La base `suivi_stages` sera créée au premier lancement.
2. Dans IntelliJ : **File > Open**, choisissez le dossier du projet, puis **Trust Project**.
3. **File > Project Structure > Project > SDK** : choisissez **21**. S'il n'apparaît pas : **Add SDK > JDK**, puis le dossier du JDK, par exemple `C:\Program Files\Java\jdk-21.0.12.1`, et nommez-le `21`.
4. Ouvrez l'onglet **Maven** à droite et cliquez sur **Reload All Maven Projects** (les deux flèches en cercle). Attendez la fin du chargement. Cette étape est nécessaire à la première ouverture : sinon IntelliJ peut garder un autre JDK et afficher des erreurs de compilation.
5. En haut à droite, lancez **1 - Application (port 8081)**, puis ouvrez http://localhost:8081 (administrateur).
6. Laissez l'application tourner, lancez aussi **2 - Interface CSR (port 3000)**, puis ouvrez http://localhost:3000 (enseignants et étudiants).

La configuration **3 - Tous les tests** exécute les tests sur une base H2 en mémoire : MySQL n'est pas nécessaire.

Si votre compte MySQL n'est pas `root` sans mot de passe, ajoutez `DB_USERNAME=...;DB_PASSWORD=...` dans **Edit Configurations > Environment variables**.

### Sans IntelliJ

Dans PowerShell, depuis le dossier du projet (`JAVA_HOME` n'est modifié que pour cette fenêtre) :

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
.\mvnw.cmd spring-boot:run
```

Dans une deuxième fenêtre, pour l'interface CSR :

```powershell
java -m jdk.httpserver -p 3000 -d "$PWD\frontend-csr"
```

Pour les tests : `.\mvnw.cmd test`

## Lancer avec Docker

Arrêtez d'abord l'application lancée depuis IntelliJ : elle utilise les mêmes ports. Démarrez Docker Desktop, puis :

```powershell
docker compose up --build -d
```

| Service | Adresse |
|---|---|
| Interface SSR (administrateur) et API | http://localhost:8081 |
| Interface CSR (enseignants et étudiants, Nginx) | http://localhost:3000 |
| MySQL | `localhost:3307`, base `suivi_stages`, compte `stages` / `stages` |

`docker compose down` arrête tout et garde les données ; `docker compose down -v` les efface aussi. Pour changer un port ou un mot de passe, copiez `.env.example` sous le nom `.env`.

## Comptes de démonstration

Ils sont créés au premier démarrage, quand la base est vide. Toutes les personnes et entreprises sont fictives.

| Rôle | Interface | Email | Mot de passe |
|---|---|---|---|
| Administrateur | SSR | `admin@iit.demo` | `Admin123!` |
| Enseignant | CSR | `leila.kammoun@iit.demo`, `sami.bouzid@iit.demo`, `hana.mezghani@iit.demo` | `Enseignant123!` |
| Étudiant avec un stage | CSR | `ines.bensalah@iit.demo`, `karim.jaziri@iit.demo` | `Etudiant123!` |
| Étudiant sans stage | CSR | `rania.cherif@iit.demo` | `Etudiant123!` |

## Architecture

```text
src/main/java/com/iit/stages/
  model/            entités JPA et énumérations
  repository/       accès aux données (Spring Data JPA)
  service/          interfaces ; impl/ contient les règles métier et les contrôles d'accès
  dto/              objets échangés avec les formulaires et l'API ; mapper/ les convertit
  controller/mvc/   pages Thymeleaf de l'administrateur (SSR)
  controller/rest/  API REST /api/v1
  security/         deux chaînes : JWT pour /api/**, session et CSRF pour les pages
  exception/        exceptions métier et leur traduction en pages ou en JSON
  config/           données de démonstration
src/main/resources/ templates/ (Thymeleaf), static/ (CSS, JS, icônes), application.properties
frontend-csr/       interface JavaScript : js/app.js (navigation), js/api.js, js/vues/ (enseignant, étudiant)
docs/uml/           diagrammes
```

Un contrôleur n'utilise jamais un repository directement, et l'API ne renvoie jamais une entité. Les contrôleurs MVC et REST appellent les mêmes services : une règle métier n'est écrite qu'une fois.

Règles principales :

- un stage est créé avec ses cinq étapes, et devient « Terminé » quand elles sont toutes validées ;
- l'avancement déclaré par l'étudiant (en %) est distinct des étapes validées par l'enseignant ;
- un enseignant n'accède qu'aux stages qu'il encadre, un étudiant qu'au sien ;
- un livrable contient au moins une description ou un lien `http(s)`.

Diagrammes : [cas d'utilisation](docs/uml/1-cas-utilisation.svg), [classes](docs/uml/2-classes.svg), [séquence SSR](docs/uml/3-sequence-affectation.svg), [séquence CSR et JWT](docs/uml/4-sequence-api-jwt.svg), [architecture](docs/uml/5-architecture.svg).

## Répartition du travail

| | Étudiant 1 | Étudiant 2 |
|---|---|---|
| Domaine | Interface SSR (administrateur) | API, CSR (enseignant et étudiant) et données |
| Code | `controller/mvc`, `templates/`, `static/` | `model`, `repository`, `service`, `dto`, `controller/rest`, `frontend-csr/` |
| Tests | `PagesSsrTest` | `PersistanceTest`, `ReglesMetierTest`, `ApiRestTest` |
| En commun | `security`, `exception`, Docker, README | `security`, `exception`, Docker, README |

## Origine du projet

Ce projet part d'un projet de référence sur le même sujet, réalisé par Melek Rekik, Yassin Abida et Moataz Triki (Groupe 1). Son découpage en couches, l'héritage des utilisateurs et le principe des deux chaînes de sécurité ont été conservés. Le périmètre a été ramené au cahier des charges ; le modèle du suivi, les services, l'API, les deux interfaces, les tests et la configuration ont été réécrits ou adaptés.

## À savoir

- `frontend-csr/css` et `frontend-csr/images` sont des copies de `src/main/resources/static`. Après une modification du style, recopiez `app.css`.
- `Address already in use` au lancement signifie que l'interface CSR (port 3000) ou l'application (port 8081) tourne déjà : ouvrez simplement son adresse. Pour la relancer, arrêtez d'abord la première (`Ctrl+C` dans son onglet, ou le carré rouge).
- Avec la MariaDB de XAMPP, Hibernate affiche l'avertissement `HHH000511` au démarrage. Il est sans conséquence.
- La clé JWT et les mots de passe par défaut conviennent à une démonstration, pas à une mise en ligne.
