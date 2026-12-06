# Règles de collaboration

## Branches

- `main` : toujours stable, **jamais de push direct** — uniquement via Pull Request.
- Une branche par membre / fonctionnalité :
  - `feature/ssr-web` — Étudiant 1
  - `feature/rest-api-csr` — Étudiant 2
  - `feature/persistence-docker` — Étudiant 3
- Correctifs : `fix/<description-courte>`.

## Commits

Format *Conventional Commits*, en anglais ou en français, un commit = une étape cohérente :

```
feat(ssr): add teacher follow-up page
feat(api): add student REST endpoints
feat(persistence): implement InternshipService
fix(ssr): escape apostrophes in Thymeleaf literals
test(api): cover validation errors
build(docker): add multi-stage Dockerfile
docs: update architecture diagram
```

## Pull Requests

1. Avant d'ouvrir la PR : `git fetch origin && git rebase origin/main`, puis `./mvnw test`.
2. Remplir le modèle de PR.
3. Au moins **un autre membre** relit et approuve.
4. Fusion par *Squash and merge* ou *Merge commit*, puis suppression de la branche.

## Conflits

- Chaque membre travaille dans ses propres paquetages (voir `docs/ARCHITECTURE.md`) : les conflits
  ne devraient concerner que le contrat partagé, `pom.xml` ou `application.yml`.
- En cas de conflit : `git rebase origin/main`, résoudre, `./mvnw test`, `git rebase --continue`,
  `git push --force-with-lease`.
- Une modification du contrat partagé (`domain`, `service`, `exception`, `security`) est annoncée à
  l'équipe et fait l'objet d'une PR dédiée.
