# Gestion des stages et du suivi des étudiants

Mini-projet *Architectures logicielles évoluées — Framework Spring* (IIT, 2026/2027).

Application Spring Boot permettant à un établissement de gérer les étudiants en stage, les
entreprises d'accueil, les enseignants encadrants et le suivi des stages (étapes, réunions,
observations, avancement, livrables).

Elle propose **deux interfaces sur le même métier** :

- **SSR** (Thymeleaf) — `http://localhost:8080/`
- **CSR** (JavaScript + API REST JSON) — `http://localhost:8080/app/`

## Stack

Java 17 · Spring Boot 3.5 · Spring MVC · Spring Data JPA · Spring Security · Thymeleaf ·
Bean Validation · H2 / PostgreSQL · Docker / Docker Compose · JUnit 5 / Mockito / MockMvc

## Démarrer

### Avec Docker (recommandé)

```bash
docker compose up --build
```

Puis ouvrir <http://localhost:8080>.

### En local (base H2 en mémoire)

```bash
./mvnw spring-boot:run          # Windows : mvnw.cmd spring-boot:run
```

### Tests

```bash
./mvnw test
```

## Comptes de démonstration

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin@iit.tn` | `admin123` |
| Enseignant | `sami.benali@iit.tn` | `changeme` |
| Enseignant | `leila.karray@iit.tn` | `changeme` |
| Étudiant | `amira.trabelsi@iit.tn` | `changeme` |
| Étudiant | `youssef.dhahri@iit.tn` | `changeme` |
| Étudiant | `ines.bouazizi@iit.tn` | `changeme` |
| Étudiant | `omar.jaziri@iit.tn` | `changeme` |
| Étudiant | `nour.bensalah@iit.tn` | `changeme` |

Les comptes créés par l'administrateur utilisent l'email comme identifiant et le mot de passe
initial `changeme` (variable `APP_DEFAULT_PASSWORD`).

## Documentation

- [Architecture et conception](docs/ARCHITECTURE.md)
- [Règles de collaboration (branches, commits, PR)](CONTRIBUTING.md)

## Équipe

| Membre | Responsabilité |
|---|---|
| Étudiant 1 | SSR et interface web (Thymeleaf, contrôleurs MVC, formulaires, navigation, sécurité web) |
| Étudiant 2 | API REST et interface CSR |
| Étudiant 3 | Métier, persistance JPA, Docker et tests de persistance |
