# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Administrateur pédagogique**: manages students, teachers and host companies, assigns supervisors, follows internship statistics.
- **Enseignant encadrant**: follows the students assigned to them: milestones to validate, follow-up meetings, observations and recommendations.
- **Étudiant stagiaire**: checks their internship, declares progress, submits links to deliverables, reads supervisor feedback.

Current primary audience (confirmed): the course professor evaluating the project through a demo video and an oral presentation. The UI must make a strong first impression while still behaving like a credible daily-use admin tool.

## Product Purpose

"Gestion des stages et du suivi des étudiants": a university application to manage internships and their follow-up. It is a 3-person school mini-project (IIT, *Architectures logicielles évoluées : Framework Spring*, 2026/2027) graded on layered architecture, SOLID/clean code, the SSR vs CSR distinction, REST, Git collaboration and Docker deployment.

## Positioning

The same business layer is exposed through two interfaces: a server-rendered one (Thymeleaf, `/`) and a client-rendered single-page app (vanilla JS over a REST API, `/app/`). Showing that one core serves both is the point of the project.

## Operating Context

- Demoed on a desktop browser via `docker compose up` (app + PostgreSQL), recorded for a video.
- Demo accounts: `admin@iit.tn` / `admin123`; teachers and students with `changeme` (see README).
- UI language: French.

## Capabilities and Constraints

- Stack: Spring Boot 3.5, Java 17, Thymeleaf (SSR), vanilla ES-module JS (CSR), one shared stylesheet `static/css/app.css`.
- SSR pages must stay server-rendered: only small progressive JavaScript is acceptable.
- No CDN or external network assets: everything is self-hosted so the Docker demo works offline.
- URLs, form field names, controllers and the texts asserted by the MockMvc tests must be preserved.
- The CSR app (owned by another team member) shares the stylesheet; its JS logic is not to be changed for visual work.
- Target screens: desktop only (confirmed).

## Brand Commitments

- Institution: IIT — Institut International de Technologie (Université Nord Américaine privée). No official logo asset is present in the repository.

## Evidence on Hand

- Seeded demo data (2 teachers, 3 companies, 5 students, 3 internships with follow-up items) created by `config/DemoDataInitializer`.
- No testimonials, metrics or imagery exist; none should be invented.

## Product Principles

1. One business core, two presentations: SSR and CSR must look like the same product.
2. Every role sees only its own work, and the next action is always obvious.
3. Follow-up state (validated milestones, declared progress, meetings) is readable at a glance.
4. Demo-ready: impressive on first look, without sacrificing clarity for real tasks.
