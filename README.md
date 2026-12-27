# API REST de gestion de conférences scientifiques

Projet universitaire **L3 Informatique (ISIL)** développé avec **Java**, **Spring Boot**, **Spring Data JPA**, **Hibernate**, **MySQL** et **Maven** (avec Maven Wrapper inclus).

---

## 1. Prérequis

- **Java JDK 17+** (testé avec JDK 25 en compilation cible Java 17)
- **MySQL 8+** (pour l'exécution normale de l'API)
- **Postman** (pour tester manuellement les endpoints via la collection fournie)
- *Maven n'a pas besoin d'être installé globalement* : le projet inclut `mvnw.cmd` (Windows) et `mvnw` (Linux/macOS).

---

## 2. Configuration MySQL et lancement

### 2.1. Créer la base de données MySQL

La base est créée automatiquement au démarrage grâce à `createDatabaseIfNotExist=true`, ou vous pouvez la créer manuellement :

```sql
CREATE DATABASE IF NOT EXISTS conference_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2.2. Vérifier `src/main/resources/application.properties`

Adaptez `username` et `password` à votre installation MySQL locale :

```properties
server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/conference_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
app.upload.dir=uploads
```

### 2.3. Lancer l'application

Sous **Windows (PowerShell ou CMD)** :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous **Linux / macOS** :

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

L'API est accessible sur `http://localhost:8080`.

### 2.4. Lancer les tests d'intégration

Les tests utilisent une base en mémoire **H2** (profil `test`), donc MySQL n'a pas besoin d'être démarré pour les exécuter :

```powershell
.\mvnw.cmd test
```

---

## 3. Diagramme de classes UML

```mermaid
classDiagram
    direction TB

    class EtatConference {
        <<enumeration>>
        OUVERTE
        FERMEE
        EN_EVALUATION
        TERMINEE
    }

    class RoleConference {
        <<enumeration>>
        EDITEUR
        AUTEUR
        EVALUATEUR
    }

    class AvisEvaluation {
        <<enumeration>>
        ACCEPTEE
        REJETEE
        REVISION
    }

    class Utilisateur {
        -Long id
        -String nom
        -String prenom
        -String email
        -String motDePasse
    }

    class Conference {
        -Long id
        -String titre
        -LocalDate dateDebut
        -LocalDate dateFin
        -String thematique
        -EtatConference etat
    }

    class RoleUtilisateurConference {
        -Long id
        -RoleConference role
    }

    class Soumission {
        -Long id
        -String titre
        -String resume
        -String cheminPdf
        -LocalDateTime dateSoumission
    }

    class AffectationEvaluation {
        -Long id
        -LocalDateTime dateAffectation
    }

    class Evaluation {
        -Long id
        -Double note
        -String commentaires
        -AvisEvaluation avis
        -LocalDateTime dateEvaluation
    }

    Conference "0..*" --> "1" Utilisateur : editeurResponsable
    Conference --> EtatConference : etat

    RoleUtilisateurConference "0..*" --> "1" Utilisateur : utilisateur
    RoleUtilisateurConference "0..*" --> "1" Conference : conference
    RoleUtilisateurConference --> RoleConference : role

    Soumission "0..*" --> "1" Conference : conference
    Soumission "0..*" --> "1" Utilisateur : auteurSoumetteur
    Soumission "0..*" --> "1..*" Utilisateur : auteurs

    AffectationEvaluation "0..*" --> "1" Soumission : soumission
    AffectationEvaluation "0..*" --> "1" Utilisateur : evaluateur

    Evaluation "0..*" --> "1" Soumission : soumission
    Evaluation "0..*" --> "1" Utilisateur : evaluateur
    Evaluation --> AvisEvaluation : avis
```

**Contraintes d'unicité en base :**
- `utilisateurs.email`
- `roles_utilisateurs_conferences (utilisateur_id, conference_id, role)`
- `affectations_evaluations (soumission_id, evaluateur_id)`
- `evaluations (soumission_id, evaluateur_id)`

---

## 4. Architecture du projet

Le code source est organisé sous `src/main/java/com/isil/conference/` selon les 6 couches demandées :

- `entity` : classes JPA persistantes (`Utilisateur`, `Conference`, `RoleUtilisateurConference`, `Soumission`, `AffectationEvaluation`, `Evaluation`) et énumérations (`EtatConference`, `RoleConference`, `AvisEvaluation`).
- `repository` : interfaces `JpaRepository` pour accéder à la base de données.
- `dto` : objets d'échange JSON validés (requêtes et réponses) sans exposition du mot de passe.
- `service` : logique métier, transactions (`@Transactional`) et vérification de toutes les règles métier.
- `controller` : exposition des endpoints REST.
- `exception` : exceptions métier et gestionnaire centralisé (`GlobalExceptionHandler` avec `@RestControllerAdvice`).

---

## 5. Règles métier implémentées (couche Service)

1. Les rôles sont gérés indépendamment pour chaque conférence (`RoleUtilisateurConference`).
2. Un utilisateur peut cumuler plusieurs rôles dans une même conférence (ex. `AUTEUR` et `EVALUATEUR`).
3. Un évaluateur ne peut ni être affecté ni évaluer un article dont il est auteur ou co-auteur (`400 Bad Request`).
4. Seul un évaluateur affecté à une soumission peut l'évaluer (`403 Forbidden`).
5. La note d'une évaluation doit être comprise entre `0` et `10` (`400 Bad Request`).
6. Une conférence dont l'état n'est pas `OUVERTE` refuse les nouvelles soumissions (`400 Bad Request`).
7. La date de fin d'une conférence doit être postérieure ou égale à sa date de début (`400 Bad Request`).
8. Seul l'éditeur responsable d'une conférence peut la modifier, changer son état, la supprimer, attribuer des rôles, affecter des évaluateurs ou consulter les évaluations (`403 Forbidden`).
9. Un évaluateur ne peut pas évaluer deux fois la même soumission (`409 Conflict`).

---

## 6. Documentation des endpoints REST

### Utilisateurs (`/api/utilisateurs`)

| Méthode | URL | Description | Statuts |
|---|---|---|---|
| `POST` | `/api/utilisateurs` | Créer un utilisateur (mot de passe haché BCrypt) | `201`, `400`, `409` |
| `GET` | `/api/utilisateurs` | Lister tous les utilisateurs | `200` |
| `GET` | `/api/utilisateurs/{id}` | Consulter un utilisateur par son ID | `200`, `404` |

Exemple `POST /api/utilisateurs` :
```json
{
  "nom": "Benali",
  "prenom": "Karim",
  "email": "karim.benali@univ.dz",
  "motDePasse": "secret123"
}
```

### Conférences (`/api/conferences`)

| Méthode | URL | Description | Statuts |
|---|---|---|---|
| `POST` | `/api/conferences` | Créer une conférence (attribue `EDITEUR` au créateur) | `201`, `400`, `404` |
| `GET` | `/api/conferences` | Consulter toutes les conférences | `200` |
| `GET` | `/api/conferences/{id}` | Consulter une conférence par son ID | `200`, `404` |
| `PUT` | `/api/conferences/{id}` | Modifier une conférence (éditeur responsable) | `200`, `400`, `403`, `404` |
| `PATCH` | `/api/conferences/{id}/etat` | Modifier l'état (`OUVERTE`, `FERMEE`, `EN_EVALUATION`, `TERMINEE`) | `200`, `400`, `403`, `404` |
| `DELETE` | `/api/conferences/{id}?editeurId=...` | Supprimer une conférence (éditeur responsable) | `204`, `403`, `404` |

Exemple `POST /api/conferences` :
```json
{
  "titre": "Conférence Internationale IA 2027",
  "dateDebut": "2027-05-10",
  "dateFin": "2027-05-12",
  "thematique": "Intelligence Artificielle",
  "editeurId": 1
}
```

### Rôles par conférence (`/api/conferences/{conferenceId}/roles`)

| Méthode | URL | Description | Statuts |
|---|---|---|---|
| `POST` | `/api/conferences/{conferenceId}/roles` | Attribuer un rôle (`EDITEUR`, `AUTEUR`, `EVALUATEUR`) | `201`, `403`, `404`, `409` |
| `GET` | `/api/conferences/{conferenceId}/roles` | Lister les rôles d'une conférence | `200`, `404` |
| `GET` | `/api/conferences/{conferenceId}/roles/utilisateur/{utilisateurId}` | Lister les rôles d'un utilisateur dans une conférence | `200`, `404` |

### Soumissions (`/api/soumissions`)

| Méthode | URL | Description | Statuts |
|---|---|---|---|
| `POST` | `/api/soumissions` | Soumettre un article (`multipart/form-data` avec `fichierPdf`) | `201`, `400`, `404` |
| `GET` | `/api/conferences/{conferenceId}/soumissions` | Lister les soumissions d'une conférence | `200`, `404` |
| `GET` | `/api/soumissions/{id}` | Consulter une soumission | `200`, `404` |
| `GET` | `/api/soumissions/{id}/pdf` | Télécharger le fichier PDF | `200`, `404` |
| `PUT` | `/api/soumissions/{id}` | Modifier une soumission (auteur soumetteur, conférence `OUVERTE`) | `200`, `400`, `403`, `404` |
| `DELETE` | `/api/soumissions/{id}?auteurId=...` | Supprimer une soumission (auteur soumetteur, conférence `OUVERTE`, non évaluée) | `204`, `400`, `403`, `404` |

Champs `form-data` pour `POST /api/soumissions` :
- `conferenceId` (texte)
- `auteurSoumetteurId` (texte)
- `titre` (texte)
- `resume` (texte)
- `auteursIds` (optionnel, texte : IDs des co-auteurs)
- `fichierPdf` (fichier `.pdf`, max 10 Mo)

### Affectations (`/api/affectations`)

| Méthode | URL | Description | Statuts |
|---|---|---|---|
| `POST` | `/api/affectations` | Affecter un évaluateur à une soumission | `201`, `400`, `403`, `404`, `409` |
| `GET` | `/api/affectations/soumission/{soumissionId}` | Lister les évaluateurs affectés à une soumission | `200`, `404` |
| `GET` | `/api/affectations/evaluateur/{evaluateurId}` | Lister les soumissions affectées à un évaluateur | `200`, `404` |

### Évaluations (`/api/evaluations`)

| Méthode | URL | Description | Statuts |
|---|---|---|---|
| `POST` | `/api/evaluations` | Évaluer une soumission affectée | `201`, `400`, `403`, `404`, `409` |
| `GET` | `/api/evaluations/evaluateur/{evaluateurId}` | Consulter les évaluations d'un évaluateur | `200`, `404` |
| `GET` | `/api/evaluations/conference/{conferenceId}?editeurId=...` | Consulter les évaluations d'une conférence (éditeur responsable) | `200`, `403`, `404` |

Exemple `POST /api/evaluations` :
```json
{
  "soumissionId": 1,
  "evaluateurId": 4,
  "note": 8.5,
  "commentaires": "Article bien rédigé et méthodologie rigoureuse.",
  "avis": "ACCEPTEE"
}
```

---

## 7. Collection Postman

Importez le fichier [Conference_API.postman_collection.json](postman/Conference_API.postman_collection.json) dans Postman.  
Les variables `baseUrl`, `editeurId`, `auteurId`, `coAuteurId`, `evaluateurId`, `conferenceId` et `soumissionId` sont préconfigurées.

Pour `POST /api/soumissions`, sélectionnez simplement un fichier `.pdf` local sur le champ `fichierPdf`.

---

## 8. Points clés pour la présentation orale

1. **Modélisation des rôles par conférence** : plutôt qu'un champ `role` figé sur `Utilisateur`, l'entité d'association ternaire `RoleUtilisateurConference` avec contrainte unique `(utilisateur_id, conference_id, role)` permet à un utilisateur d'être `EDITEUR` dans une conférence et `AUTEUR` + `EVALUATEUR` dans une autre.
2. **Liste des auteurs reliée à `Utilisateur`** : l'association `@ManyToMany` `Soumission.auteurs` garantit une vérification fiable de l'anti-auto-évaluation par identifiant (`id`) et évite les problèmes d'homonymes qu'aurait posés une simple liste de noms.
3. **Relations `@ManyToOne` unidirectionnelles et DTO** : ce choix évite les boucles infinies de sérialisation JSON (`StackOverflowError`), les erreurs `LazyInitializationException`, et garantit que `motDePasse` n'est jamais exposé dans les réponses API.
4. **Sécurité proportionnée au niveau L3** : les mots de passe sont hachés avec **BCrypt** (`spring-security-crypto`) sans alourdir le projet avec Spring Security/JWT. L'identifiant de l'acteur (`editeurId`, `auteurId`, `evaluateurId`) est transmis explicitement pour simuler l'utilisateur connecté et rester facile à tester sous Postman.
5. **Gestion centralisée des exceptions** : `@RestControllerAdvice` (`GlobalExceptionHandler`) traduit chaque exception métier en code HTTP adapté (`400`, `403`, `404`, `409`) avec un JSON uniforme.
6. **Tests d'intégration reproductibles** : `ConferenceApiIntegrationTest` utilise `MockMvc` et H2 (profil `test`) afin de vérifier toutes les règles métier indépendamment de l'installation MySQL locale.
