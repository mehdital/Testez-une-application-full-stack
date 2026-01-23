# Yoga App Studio

Ce projet est une application full-stack de gestion de studio de Yoga, comprenant un backend Spring Boot et un frontend Angular.

## Prérequis

* **Docker** (recommandé pour la base de données)
* **Java 11** (pour le backend)
* **Node.js 16** (recommandé) ou version compatible (pour le frontend)
* **Angular CLI** (installé via npm)

## 1. Installation de la base de données

Nous utilisons **Docker** pour simplifier l'installation de la base de données MySQL.

1. A la racine du projet, exécutez :
   ```bash
   docker-compose up -d
   ```
   Cela lancera une base de données MySQL sur le port `3306` avec le schéma initial pré-chargé (tables et utilisateurs).

## 2. Installation et lancement du backend (Spring Boot)

1. Accédez au dossier `back` :
   ```bash
   cd back
   ```
2. Installez les dépendances et compilez le projet :
   ```bash
   mvn clean install
   ```
3. Démarrez le serveur :
   ```bash
   mvn spring-boot:run
   ```

Le backend sera accessible sur `http://localhost:8080`.

## 3. Installation et lancement du frontend (Angular)

1. Accédez au dossier `front` :
   ```bash
   cd front
   ```
2. Installez les dépendances :
   ```bash
   npm install
   ```
3. Démarrez l'application :
   ```bash
   npm start
   ```

Le frontend sera accessible sur `http://localhost:4200`.

## 4. Tests et rapports de couverture (commandes rapides)

### Backend (unitaires + intégration)

```bash
cd back
mvn clean test
```

Rapport HTML : `back/target/site/jacoco/index.html`

### Frontend (unitaires Jest)

```bash
cd front
npm run test:coverage
```

Rapport HTML : `front/coverage/jest/lcov-report/index.html`  
Résumé texte : affiché dans le terminal

### End-to-end (Cypress)

```bash
cd front
npm run e2e:run:coverage
```

Rapport HTML : `front/coverage/lcov-report/index.html`  
Résumé texte : affiché dans le terminal  
Vidéos/captures : `front/cypress/videos` et `front/cypress/screenshots`

## 5. Lancer tous les tests sur une autre machine (pas a pas)

### Prérequis locaux

* **Java 11**
* **Node.js 16**
* **Angular CLI 14**
* **Docker** (pour la base de données MySQL)
* **Chrome** (requis pour les tests Cypress)

### Installation du projet

```bash
git clone <URL_DU_REPO>
cd Testez-une-application-full-stack
```

### Base de données

```bash
docker-compose up -d
```

### Backend

```bash
cd back
mvn clean install
```

### Frontend

```bash
cd front
npm install
```

### Tests Backend

```bash
cd back
mvn clean test
```

Rapport : `back/target/site/jacoco/index.html`

### Tests Frontend (Jest)

```bash
cd front
npm run test:coverage
```

Rapport : `front/coverage/jest/lcov-report/index.html`

### Tests End-to-End (Cypress)

Sur certaines machines Windows, Cypress a besoin de deux variables d'environnement
pour verifier l'installation correctement.

PowerShell :
```powershell
$env:ELECTRON_RUN_AS_NODE=''; $env:CYPRESS_VERIFY_TIMEOUT='120000'; npm run e2e:run:coverage
```

CMD :
```cmd
set ELECTRON_RUN_AS_NODE=
set CYPRESS_VERIFY_TIMEOUT=120000
npm run e2e:run:coverage
```

Rapport : `front/coverage/lcov-report/index.html`

### Execution rapide (optionnel)

```bash
# Backend
cd back
mvn clean test

# Front unitaires
cd ../front
npm run test:coverage

# E2E
npm run e2e:run:coverage
```

## 6. Utilisation de l'application (vérification manuelle)

Identifiants par défaut :
* **Admin** : `yoga@studio.com` / `test!1234`
* **Utilisateur** : (à créer via le formulaire d'inscription)

### Scénario Admin
1. Connectez-vous en tant qu'Admin.
2. Créez une session de Yoga.
3. Modifiez ou supprimez la session.
4. Déconnectez-vous.

### Scénario Utilisateur
1. Inscrivez-vous avec un nouvel email.
2. Connectez-vous.
3. Participez à une session disponible.
4. Déconnectez-vous.
