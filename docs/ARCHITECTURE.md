# Architecture — Gestion des stages et du suivi des étudiants

## 1. Vue d'ensemble

Une seule application Spring Boot (Java 17, Spring Boot 3.5) expose **deux interfaces** sur le même cœur métier :

| | SSR — *Server-Side Rendering* | CSR — *Client-Side Rendering* |
|---|---|---|
| Où le HTML est produit | Sur le serveur (Thymeleaf) | Dans le navigateur (JavaScript) |
| Ce que reçoit le navigateur | Une page HTML complète | Une page vide + du JS, puis du **JSON** via l'API REST |
| Contrôleurs | `@Controller` → nom de vue | `@RestController` → DTO JSON |
| URL | `/admin/**`, `/teacher/**`, `/student/**` | page `/app/`, données `/api/**` |
| Navigation | Chaque clic recharge une page | Le JS met à jour la page sans rechargement |

Les deux interfaces appellent **les mêmes services** : la logique métier n'est écrite qu'une fois.
C'est le cœur de l'exercice : montrer que la séparation en couches permet de brancher plusieurs
présentations sur le même métier.

## 2. Style architectural : architecture en couches

```
            Navigateur
     ┌──────────┴───────────┐
     │ HTML (SSR)           │ JSON (CSR)
┌────▼─────────────┐ ┌──────▼────────────┐
│ web.ssr          │ │ web.api           │   Présentation
│ @Controller      │ │ @RestController   │   (formulaires / DTO, validation)
│ + templates      │ │ + static/app (JS) │
└────────┬─────────┘ └─────────┬─────────┘
         └──────────┬──────────┘
            ┌───────▼────────┐
            │ service        │  Interfaces (contrat)        Métier
            │ service.impl   │  Implémentations @Service    (règles, transactions)
            └───────┬────────┘
            ┌───────▼────────┐
            │ repository     │  Spring Data JPA             Persistance
            └───────┬────────┘
            ┌───────▼────────┐
            │ domain         │  Entités JPA                 Modèle
            └───────┬────────┘
                    ▼
        H2 (dev) / PostgreSQL (Docker)
```

Règles de dépendance : une couche ne dépend que de celle du dessous. `web.ssr` et `web.api` ne se
connaissent pas ; aucun contrôleur n'accède à un repository.

## 3. Paquetages

```
tn.iit.gestionstages
├── domain            Entités JPA + enums (Student, Teacher, Company, Internship, Milestone,
│                     Meeting, Observation, ProgressReport, Deliverable, AppUser, Role…)
├── exception         BusinessRuleException, ResourceNotFoundException
├── service           Interfaces des services, InternshipStatistics
│   ├── command       Records d'entrée des services (StudentCommand, InternshipCommand…)
│   └── impl          Implémentations @Service @Transactional
├── repository        Interfaces Spring Data JPA
├── security          SecurityConfig, AppUserPrincipal, AppUserDetailsService
├── config            Initialisation des données de démonstration
└── web
    ├── ssr           Contrôleurs MVC Thymeleaf (admin / teacher / student / common / form)
    └── api           Contrôleurs REST, DTO, mappers, gestion des erreurs JSON
```

## 4. Principes SOLID appliqués

| Principe | Application concrète |
|---|---|
| **S** — Responsabilité unique | Un contrôleur par ressource et par rôle (`TeacherMilestoneController`, `TeacherMeetingController`…). Les formulaires (`StudentForm`) ne font que porter et valider la saisie. |
| **O** — Ouvert/fermé | Ajouter l'interface CSR n'a demandé **aucune modification** du métier : on ajoute un adaptateur (`web.api`) à côté de `web.ssr`. |
| **L** — Substitution de Liskov | `Student` et `Teacher` héritent de `Person` sans en changer le contrat ; les tests remplacent chaque service par un mock sans que les contrôleurs le voient. |
| **I** — Ségrégation des interfaces | Un service par agrégat (`MilestoneService`, `MeetingService`…) plutôt qu'un « StageService » géant : chaque contrôleur ne dépend que de ce qu'il utilise. |
| **D** — Inversion des dépendances | Les contrôleurs dépendent des **interfaces** du paquetage `service`, jamais des implémentations ; injection par constructeur. |

Autres choix « clean code » :
- **Modèle riche** : les règles propres à une entité vivent dans l'entité (`Milestone.validate()`, `Meeting.complete()`, `Internship.getValidatedProgress()`).
- **Commands** : les services reçoivent des records immuables, jamais des entités construites par la présentation.
- **Pas d'entité exposée en JSON** : l'API ne renvoie que des DTO (évite les cycles et les fuites de données).
- **Erreurs métier typées** : `BusinessRuleException` / `ResourceNotFoundException`, traduites en page d'erreur (SSR) ou en `ProblemDetail` JSON (CSR).

## 5. Modèle du domaine

```
Teacher 1 ─── * Student 1 ─── 0..1 Internship * ─── 1 Company
 (supervisor)                       │
                                    ├── * Milestone       (étapes, validées par l'encadrant)
                                    ├── * Meeting         (réunions de suivi + compte rendu)
                                    ├── * Observation     (observations / recommandations)
                                    ├── * ProgressReport  (avancement déclaré par l'étudiant)
                                    └── * Deliverable     (liens vers les livrables)

AppUser (username, passwordHash, role) ── 0..1 Teacher | 0..1 Student
```

`Internship` est la racine d'agrégat du suivi : ses éléments sont créés/supprimés avec lui
(`cascade = ALL, orphanRemoval = true`).

## 6. Sécurité

- Authentification par formulaire (`/login`), session HTTP partagée par SSR et CSR.
- Rôles : `ADMIN` → `/admin/**`, `/api/admin/**` ; `TEACHER` → `/teacher/**`, `/api/teacher/**` ;
  `STUDENT` → `/student/**`, `/api/student/**`.
- Un enseignant n'accède qu'aux stages de **ses** étudiants (`InternshipService.findSupervisedBy`),
  un étudiant qu'à **son** stage (`findByStudent`).
- Protection CSRF active : Thymeleaf ajoute le jeton aux formulaires ; le client CSR le récupère via
  `GET /api/auth/me` et l'envoie dans l'en-tête `X-CSRF-TOKEN`.
- Requête `/api/**` non authentifiée → `401` (pas de redirection HTML).

## 7. Répartition du travail

| Membre | Rôle | Paquetages / fichiers | Branche |
|---|---|---|---|
| Étudiant 1 | SSR et interface web | `web.ssr`, `templates/`, `static/css/`, `security/SecurityConfig` | `feature/ssr-web` |
| Étudiant 2 | API REST et CSR | `web.api`, `static/app/` | `feature/rest-api-csr` |
| Étudiant 3 | Métier, persistance, intégration | `service.impl`, `repository`, `config`, `security/AppUserDetailsService`, Docker, CI | `feature/persistence-docker` |

Le **contrat partagé** (`domain`, `exception`, interfaces `service` + `command`, `security`) a été
posé au démarrage sur `main` : chacun développe contre ces interfaces en parallèle, et teste sa couche
isolément (mocks). Toute modification du contrat passe par une PR revue par les trois membres.

## 8. Déploiement

```
┌──────────────── docker compose ────────────────┐
│  ┌─────────────────────┐   ┌─────────────────┐ │
│  │ app                 │   │ db              │ │
│  │ eclipse-temurin:17  │──►│ postgres:16     │ │
│  │ Spring Boot :8080   │   │ volume pgdata   │ │
│  └─────────────────────┘   └─────────────────┘ │
└───────────────▲────────────────────────────────┘
                │ http://localhost:8080
           Navigateur
```

- Profil `dev` (par défaut) : base H2 en mémoire, données de démonstration.
- Profil `docker` : PostgreSQL, configuration par variables d'environnement.
