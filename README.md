# Gestion des stages et du suivi des étudiants

Mini-projet Spring Boot, Institut International de Technologie (IIT), 2026-2027.

L'application suit chaque stage en cinq étapes : cahier des charges, conception, réalisation, rapport, présentation.

| Rôle | Interface | Fonctionnalités |
|---|---|---|
| Administrateur | SSR (Thymeleaf), http://localhost:8081 | Gérer les étudiants, enseignants, entreprises et stages ; affecter les enseignants ; consulter les statistiques |
| Enseignant | CSR (JavaScript), http://localhost:3000 | Suivre ses étudiants, gérer les réunions, ajouter des observations, valider les étapes |
| Étudiant | CSR (JavaScript), http://localhost:3000 | Consulter son stage, déclarer son avancement, déposer des livrables |

**Technologies :** Java 21, Spring Boot 3.5 (MVC, Data JPA, Security), Thymeleaf, API REST avec JWT, MySQL, Docker.

## Lancer le projet

### Avec Docker

```powershell
docker compose up --build -d
```

### Sans Docker

Il faut le JDK 21 ou plus récent et MySQL sur le port 3306 (par exemple XAMPP). La base est créée au premier lancement.

```powershell
.\mvnw.cmd spring-boot:run
```

Dans une deuxième fenêtre, pour l'interface CSR :

```powershell
java -m jdk.httpserver -p 3000 -d "$PWD\frontend-csr"
```

Si le compte MySQL n'est pas `root` sans mot de passe, définissez `DB_USERNAME` et `DB_PASSWORD`.

Tests (MySQL n'est pas nécessaire) : `.\mvnw.cmd test`

## Comptes de démonstration

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | `admin@iit.demo` | `Admin123!` |
| Enseignant | `leila.kammoun@iit.demo` | `Enseignant123!` |
| Étudiant | `ines.bensalah@iit.demo` | `Etudiant123!` |

Ces comptes et la clé JWT par défaut sont réservés à la démonstration.

## Architecture

Contrôleurs (MVC et REST) → services → repositories → base de données. Les deux interfaces utilisent les mêmes services.

Rapport : [PDF](docs/rapport/Rapport.pdf), [Word](docs/rapport/Rapport.docx).

Diagrammes : [cas d'utilisation](docs/uml/1-cas-utilisation.svg), [architecture](docs/uml/5-architecture.svg), [paquetages](docs/uml/6-paquetages.svg), [contrôleurs](docs/uml/7-classes-controleurs.svg), [services](docs/uml/8-classes-services.svg), [repositories](docs/uml/9-classes-repositories.svg), [entités](docs/uml/2-classes.svg), [déploiement](docs/uml/10-deploiement.svg), [séquence SSR](docs/uml/3-sequence-affectation.svg), [séquence CSR](docs/uml/4-sequence-api-jwt.svg).

## Équipe

Ahmed Walha et Ahmed Makni. Les deux membres ont participé à toutes les parties.

## Origine

Projet adapté d'un projet de référence de Melek Rekik, Yassin Abida et Moataz Triki (Groupe 1). Le découpage en couches, l'héritage des utilisateurs et les deux chaînes de sécurité en sont conservés ; le reste a été réécrit ou adapté.
