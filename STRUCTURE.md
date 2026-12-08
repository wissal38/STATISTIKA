# Structure du projet STATISTIKA

Ce document décrit la structure des deux principaux dossiers du projet : `backend` et `statistika-frontend`.

## 1. Dossier `backend`

### Contenu principal
- `pom.xml`
  - Fichier Maven principal du backend.
- `src/`
  - `main/java/com/ommp/statistika/`
    - `config/` : configuration Spring Boot et propriétés de l'application.
    - `controller/` : contrôleurs REST exposant les API.
    - `dto/` : objets de transfert de données entre couche service et API.
    - `entity/` : entités JPA représentant le modèle métier et la base de données.
    - `exception/` : gestion des exceptions personnalisées et des réponses d'erreur.
    - `mapper/` : mappers pour transformer des entités en DTO et inversement.
    - `repository/` : interfaces Spring Data JPA pour l'accès aux données.
    - `security/` : classes de sécurité, authentification et autorisation.
    - `service/` : interfaces de service métier.
    - `StatistikaBackendApplication.java` : classe principale de démarrage Spring Boot.
  - `main/resources/`
    - `application.yml` : configuration du backend (serveur, base de données, etc.).
    - `db/migration/` : scripts de migration de base de données.
    - `import-cleaning-rules.yml` : règles de nettoyage des imports.
    - `import-config.yml` : configuration du mapping d'import de fichiers.
- `src/test/java/` : tests unitaires et tests d'intégration.

### Fichiers et utilitaires supplémentaires
- `data/` : données de test ou bases de données de développement.
- `sample_import.csv` : exemple de fichier d'import utilisé par le backend.
- `request.json` / `import_response.json` / `stats_response.json` : exemples de requêtes et réponses.
- `query.sql`, `query_ports.sql` : scripts SQL pour interroger ou préparer des données.
- `count.sql` / `count.jsh` : scripts de comptage ou de génération.
- `generate_test_manifeste.py` : script Python de génération de manifestes de test.
- `H2Count.java`, `query_db.java`, `tempH2Count.java` : classes utilitaires Java.
- `tmp_login_check.py` : utilitaire Python pour des vérifications de login.
- `test-manifeste-import-structure.csv` / `test-manifeste-import.xlsx` : exemples de structure et tests d'import.
- `target/` : dossier de compilation Maven, contenant les classes générées et le JAR.

## 2. Dossier `statistika-frontend`

### Contenu principal
- `package.json` / `package-lock.json`
  - Dépendances npm et scripts du frontend Angular.
- `angular.json`
  - Configuration du projet Angular.
- `tsconfig.json`, `tsconfig.app.json`, `tsconfig.spec.json`
  - Configuration TypeScript pour le projet et les tests.
- `src/`
  - `index.html` : page HTML d'entrée.
  - `main.ts` : point d'entrée principal du client Angular.
  - `main.server.ts` : point d'entrée pour le rendu côté serveur (SSR).
  - `server.ts` : serveur Express utilisé pour SSR.
  - `styles.scss` : styles globaux de l'application.
  - `app/`
    - `app.ts` : module principal du frontend.
    - `app.config.ts` / `app.config.server.ts` : configuration de l'application.
    - `app.routes.ts` / `app.routes.server.ts` : définition des routes côté client et serveur.
    - `app.html` : gabarit principal Angular.
    - `app.scss` : styles spécifiques à l’application.
    - `analyse-escale/` : composant d’analyse d’escale.
    - `auth/` : gestion de l’authentification, notamment `login.component.ts` et `auth.interceptor.ts`.
    - `dashboard.component.ts` : tableau de bord principal.
    - `import/` : composants et service d’import de données, template de page d’import.
    - `indicateurs/` : composants de visualisation d’indicateurs.
    - `kpi/` : composants et service KPI, y compris `kpi-dashboard`, `kpi-donut`, `kpi-gauge`, `kpi-header`.
    - `layout/` : structure de l’application.
      - `sidebar/` : composant de barre latérale.
      - `topbar/` : composant de barre supérieure.
    - `manifeste-import.component.ts` : composant d’import de manifeste.
    - `page-placeholder.component.ts` : composant de page de substitution.
    - `performance/` : dossier dédié aux optimisations ou mesures de performance.
    - `shared/` : composants et services partagés.
    - `ur-navires/` : gestion des routes ou des données navires.
  - `environments/`
    - `environment.ts` : configuration d’environnement par défaut.
    - `environment.prod.ts` : configuration de production.
- `public/`
  - `favicon.ico` : icône du site.

### Notes
- Le frontend est un projet Angular avec SSR (`@angular/platform-server`) et un serveur Express simple.
- Le backend est un projet Spring Boot avec persistence JPA et un ensemble de scripts/supports pour l’import de données.

---

## Où placer ce fichier ?
- Ce fichier est créé à la racine du workspace : `STRUCTURE.md`.
- Il documente précisément l’organisation des deux dossiers principaux.
