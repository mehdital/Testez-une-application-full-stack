# Yoga App

Ce projet est une application full-stack de gestion de studio de Yoga, comprenant un backend Spring Boot et un frontend Angular.

## Prérequis

Assurez-vous d'avoir les outils suivants installés sur votre machine :

* **Node.js** et **npm** (pour le frontend)
* **Java** (JDK 1.8) et **Maven** (pour le backend)
* **MySQL** (pour la base de données)

## Installation de la Base de Données

1. Assurez-vous que votre serveur MySQL est lancé.
2. Créez une base de données nommée `test`. <!-- Vérifié dans application.properties -->
3. Exécutez le script SQL fourni pour créer les tables et insérer les données initiales :

    ```bash
    mysql -u [votre_user] -p test < ressources/sql/script.sql
    ```

    *(Le chemin vers le script est relatif à la racine du projet)*

## Backend (Spring Boot)

### Installation

Accédez au dossier `back` et installez les dépendances :

```bash
cd back
mvn clean install
```

### Lancement

Démarrez le serveur backend :

```bash
mvn spring-boot:run
```

Le serveur sera accessible à l'adresse `http://localhost:8080`.

### Tests et Couverture

Pour lancer les tests unitaires et d'intégration :

```bash
mvn clean test
```

Une fois les tests terminés, le rapport de couverture de code **JaCoCo** est généré dans :
`back/target/site/jacoco/index.html`

## Frontend (Angular)

### Installation

Accédez au dossier `front` et installez les dépendances :

```bash
cd front
npm install
```

### Lancement

Démarrez l'application frontend :

```bash
npm start
```

L'application sera accessible à l'adresse `http://localhost:4200`.

### Tests Unitaires et Couverture (Jest)

Pour lancer les tests unitaires (Jest) :

```bash
npm test
```

Pour générer le rapport de couverture des tests unitaires :

```bash
npm test -- --coverage
```

Le rapport se trouvera dans le dossier `front/coverage`.

### Tests End-to-End (Cypress) et Couverture

Pour lancer les tests E2E avec Cypress :

```bash
npx cypress run
```

Pour inclure la couverture de code dans les tests E2E :

1. Lancez le serveur instrumenté dans un terminal :

    ```bash
    npm run e2e
    ```

2. Le rapport de couverture E2E sera généré dans le dossier `front/coverage` ou `.nyc_output`.
