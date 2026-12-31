# Gestion des stages et du suivi des étudiants

Mini-projet Framework Spring (IIT, 2026/2027).
Spring Boot 3.1.5, Java 17, Spring MVC + Thymeleaf (SSR), API REST + Angular 20 (CSR),
Spring Data JPA (MySQL), Spring Security, Docker.

## Lancer en local (XAMPP)
1. Démarrer **MySQL** dans XAMPP (la base `gestion_stages` est créée automatiquement).
2. Eclipse : `File > Import > Existing Maven Projects`, puis `GestionStagesApplication` > `Run As > Spring Boot App`
   (ou `mvn spring-boot:run`).
3. Interface Thymeleaf (SSR) : http://localhost:8081
4. Interface Angular (CSR), dans un second terminal :
```
cd frontend
npm install
npm start
```
   puis ouvrir http://localhost:4200 (les appels `/api` sont relayés vers le port 8081).

Les comptes de démonstration (admin, enseignant, étudiant) sont définis dans
`src/main/java/spring/stages/config/DonneesInitiales.java`.

## Lancer avec Docker
```
copy .env.example .env      (puis renseigner DB_PASSWORD)
docker compose up --build
```

## Tests
`mvn test` (base H2 en mémoire, MySQL non requis).

## Structure (`spring.stages`)
| Paquetage | Rôle |
|---|---|
| `model` | entités JPA et énumérations |
| `repository` | accès aux données (Spring Data) |
| `service` | règles métier et contrôle d'accès aux stages |
| `controller` | contrôleurs MVC (pages Thymeleaf) |
| `rest`, `dto` | API REST et objets échangés |
| `security` | authentification et autorisations |
| `exception` | gestion des erreurs |
| `config` | données initiales |

`frontend/src/app` : `core` (service d'API, authentification, gardes) et `pages` (écrans).

## API REST (authentification HTTP Basic)
| Méthode | URL | Rôle |
|---|---|---|
| GET | `/api/me`, `/api/stages`, `/api/stages/{id}` | tous (limité à ses stages) |
| GET | `/api/stages/{id}/etapes`, `/api/stages/{id}/observations` | tous (ses stages) |
| POST | `/api/stages/{id}/etapes` | étudiant |
| PUT | `/api/etapes/{id}/valider` | enseignant |
| POST | `/api/stages/{id}/observations` | enseignant |
| GET, POST, PUT, DELETE | `/api/entreprises[/{id}]`, `/api/etudiants[/{id}]`, `/api/enseignants[/{id}]` | administrateur |
| POST, PUT, DELETE | `/api/stages[/{id}]` | administrateur |
| GET | `/api/stages/{id}/reunions`, `/api/stages/{id}/livrables` | tous (ses stages) |
| POST, DELETE | `/api/stages/{id}/reunions`, `/api/reunions/{id}` | enseignant |
| POST | `/api/stages/{id}/livrables` | étudiant |
| GET | `/api/statistiques` | administrateur |

## Travail à trois (Git)
Une branche par étudiant (`feature/ssr`, `feature/rest-csr`, `feature/metier-docker`), puis Pull Request vers `main`
relue par un autre membre.

| Étudiant | Parties |
|---|---|
| 1 : SSR | `controller`, `templates` |
| 2 : REST et CSR | `rest`, `dto`, `frontend` |
| 3 : métier et intégration | `model`, `repository`, `service`, `security`, `test`, Docker |
