# Gestion Commandes Fournisseurs

## Description du projet

Application Spring Boot pour la gestion des commandes fournisseurs. Cette application permet de gérer les fournisseurs, les commandes, les produits et le suivi des approvisionnements avec une valorisation des stocks basée sur la méthode CUMP (Coût Unitaire Moyen Pondéré).

## Technologies utilisées

- **Spring Boot 3.2.5** - Framework principal
- **Spring Data JPA** - Gestion de la persistance des données
- **Spring Web** - API REST
- **MapStruct 1.6.0** - Mapping entre entités et DTOs
- **Liquibase** - Gestion des migrations de base de données
- **Springdoc OpenAPI 2.2.0** - Documentation automatique de l'API
- **Jakarta Validation** - Validation des données
- **Lombok 1.18.34** - Réduction du code boilerplate
- **PostgreSQL** - Base de données (production)
- **H2** - Base de données (développement/tests)
- **Java 17** - Version du JDK

## Structure des packages

```
src/main/java/com/example/spring_boot/
├── config/          # Configuration de l'application
├── controller/      # Contrôleurs REST
├── dto/            # Data Transfer Objects
├── exception/      # Gestion des exceptions personnalisées
├── mapper/         # Mappers MapStruct
├── model/          # Entités JPA
├── repository/     # Repositories Spring Data
├── service/        # Interfaces des services
├── service/impl/   # Implémentations des services
└── util/           # Classes utilitaires
```

## Installation et démarrage

### Prérequis

- **Java 17** (requis pour Spring Boot 3.x)
- Maven 3.6+
- PostgreSQL (optionnel, H2 disponible pour le développement)

#### Installation Java 17

**Windows :**
1. Télécharger OpenJDK 17 depuis https://adoptium.net/temurin/releases/
2. Installer et configurer JAVA_HOME :
```cmd
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
```

**Alternative avec SDKMAN (recommandé) :**
```bash
# Installer SDKMAN
curl -s "https://get.sdkman.io" | bash

# Installer Java 17
sdk install java 17.0.9-tem
sdk use java 17.0.9-tem
```

**Vérification :**
```cmd
java -version
# Doit afficher : openjdk version "17.0.x"
```

### Configuration de la base de données

#### Option 1: PostgreSQL (Production)

1. Créer une base de données PostgreSQL :
```sql
CREATE DATABASE tricol_db;
```

2. Utiliser le fichier `application.properties` existant :
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tricol_db
spring.datasource.username=postgres
spring.datasource.password=123456
spring.datasource.driver-class-name=org.postgresql.Driver
```

#### Option 2: H2 (Développement)

Créer un fichier `application-dev.properties` :
```properties
spring.application.name=gestion-commandes-fournisseurs
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console (accessible via http://localhost:8080/h2-console)
spring.h2.console.enabled=true

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Liquibase
spring.liquibase.change-log=classpath:db/changelog/changelog-master.xml

# Configuration métier
app.stock.valorisation-method=CUMP
```

### Démarrage de l'application

1. **Cloner le projet**
```bash
git clone <repository-url>
cd Gestion-des-Approvisionnements
```

2. **Installer les dépendances**
```bash
mvn clean install
```

3. **Démarrer l'application**

#### Option A: Avec Java 17 (recommandé)
```bash
# Avec H2 (développement)
mvn spring-boot:run

# Avec H2 (profil dev avec logs détaillés)
mvn spring-boot:run -Dspring.profiles.active=dev

# Avec PostgreSQL (production)
mvn spring-boot:run -Dspring.profiles.active=prod
```

#### Option B: Avec Java 8 (temporaire)
```bash
# Utiliser le profil java8 temporaire
mvn spring-boot:run -Dspring.profiles.active=java8
```

**L'application sera accessible sur :** `http://localhost:8080`

#### URLs importantes :
- **API Health Check** : http://localhost:8080/api/health
- **Info Application** : http://localhost:8080/api/info  
- **Swagger UI** : http://localhost:8080/swagger-ui.html
- **API Docs JSON** : http://localhost:8080/v3/api-docs
- **H2 Console** : http://localhost:8080/h2-console (avec H2)
- **Énumérations** : http://localhost:8080/api/enums

### Exécution de Liquibase

Les migrations Liquibase s'exécutent automatiquement au démarrage. Pour les exécuter manuellement :

```bash
# Appliquer les changements
mvn liquibase:update

# Voir l'état des migrations
mvn liquibase:status

# Générer un changelog depuis la base existante
mvn liquibase:generateChangeLog
```

## Documentation API

### Swagger UI

Une fois l'application démarrée, la documentation interactive Swagger est disponible sur :
- **Swagger UI** : http://localhost:8080/swagger-ui.html
- **OpenAPI JSON** : http://localhost:8080/v3/api-docs

## Endpoints principaux

### Fournisseurs

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/fournisseurs` | Lister tous les fournisseurs |
| GET | `/api/fournisseurs/{id}` | Obtenir un fournisseur par ID |
| POST | `/api/fournisseurs` | Créer un nouveau fournisseur |
| PUT | `/api/fournisseurs/{id}` | Modifier un fournisseur |
| DELETE | `/api/fournisseurs/{id}` | Supprimer un fournisseur |

### Commandes

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/commandes` | Lister toutes les commandes |
| GET | `/api/commandes/{id}` | Obtenir une commande par ID |
| POST | `/api/commandes` | Créer une nouvelle commande |
| PUT | `/api/commandes/{id}` | Modifier une commande |
| PUT | `/api/commandes/{id}/statut` | Changer le statut d'une commande |
| DELETE | `/api/commandes/{id}` | Supprimer une commande |

### Produits

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/produits` | Lister tous les produits |
| GET | `/api/produits/{id}` | Obtenir un produit par ID |
| POST | `/api/produits` | Créer un nouveau produit |
| PUT | `/api/produits/{id}` | Modifier un produit |
| GET | `/api/produits/{id}/stock` | Obtenir le stock d'un produit |

### Stock

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/stock` | Lister l'état du stock |
| GET | `/api/stock/valorisation` | Obtenir la valorisation du stock (CUMP) |
| POST | `/api/stock/entree` | Enregistrer une entrée de stock |
| POST | `/api/stock/sortie` | Enregistrer une sortie de stock |

## Utilisation des Énumérations

### StatutCommande
```java
// Valeurs disponibles
EN_ATTENTE   - "En attente" (modifiable, annulable)
VALIDEE      - "Validée" (non modifiable, annulable)  
LIVREE       - "Livrée" (non modifiable, non annulable)
ANNULEE      - "Annulée" (non modifiable, non annulable)

// Méthodes utilitaires
StatutCommande.EN_ATTENTE.isModifiable()  // true
StatutCommande.LIVREE.isAnnulable()       // false
StatutCommande.fromLibelle("En attente")  // EN_ATTENTE
```

### TypeMouvement  
```java
// Valeurs disponibles
ENTREE       - "Entrée" (impact positif sur stock)
SORTIE       - "Sortie" (impact négatif sur stock)
AJUSTEMENT   - "Ajustement" (peut être positif ou négatif)

// Méthodes utilitaires
TypeMouvement.ENTREE.isPositiveImpact()     // true
TypeMouvement.SORTIE.isNegativeImpact()     // true
TypeMouvement.AJUSTEMENT.isAdjustment()     // true
```

### ValuationMethod
```java
// Valeurs disponibles  
FIFO - "First In First Out" (chronologique)
CUMP - "Coût Unitaire Moyen Pondéré" (moyenne)

// Méthodes utilitaires
ValuationMethod.FIFO.isChronological()  // true
ValuationMethod.CUMP.isAverage()        // true
ValuationMethod.fromCode("CUMP")        // CUMP
```

## Exemples d'appels Postman

### 1. Créer un fournisseur

**POST** `http://localhost:8080/api/fournisseurs`

```json
{
    "societe": "ACME Corporation",
    "adresse": "123 Rue de la République",
    "contact": "Jean Dupont",
    "email": "contact@acme-corp.com",
    "telephone": "+33-1-23-45-67-89",
    "ville": "Paris",
    "codePostal": "75001",
    "pays": "France",
    "ice": "FR123456789",
    "commentaires": "Fournisseur principal pour les équipements informatiques"
}
```

### 1.1. Lister les fournisseurs avec pagination

**GET** `http://localhost:8080/api/fournisseurs?page=0&size=10&sortBy=societe&actif=true`

### 1.2. Rechercher des fournisseurs

**GET** `http://localhost:8080/api/fournisseurs/search?q=ACME`

### 1.3. Obtenir un fournisseur par ID

**GET** `http://localhost:8080/api/fournisseurs/1`

### 1.4. Mettre à jour un fournisseur

**PUT** `http://localhost:8080/api/fournisseurs/1`

```json
{
    "societe": "ACME Corporation SARL",
    "adresse": "456 Boulevard de la République",
    "contact": "Jean Dupont",
    "email": "contact@acme-corp.com",
    "telephone": "+33-1-23-45-67-89",
    "ville": "Lyon",
    "codePostal": "69001",
    "pays": "France",
    "ice": "FR123456789",
    "actif": true,
    "commentaires": "Fournisseur principal - nouveau siège à Lyon"
}
```

### 1.5. Désactiver un fournisseur

**DELETE** `http://localhost:8080/api/fournisseurs/1`

### 1.6. Statistiques des fournisseurs

**GET** `http://localhost:8080/api/fournisseurs/stats`

Réponse :
```json
{
    "total": 10,
    "actifs": 8,
    "inactifs": 2
}
```

### 2. Créer une commande

**POST** `http://localhost:8080/api/commandes`

```json
{
    "fournisseurId": 1,
    "dateCommande": "2025-11-03",
    "statut": "EN_COURS",
    "lignesCommande": [
        {
            "produitId": 1,
            "quantite": 100,
            "prixUnitaire": 15.50
        },
        {
            "produitId": 2,
            "quantite": 50,
            "prixUnitaire": 25.00
        }
    ]
}
```

### 3. Créer un produit

**POST** `http://localhost:8080/api/produits`

```json
{
    "nom": "Produit Test",
    "description": "Description du produit test",
    "reference": "PROD-001",
    "categorie": "ELECTRONIQUE",
    "prixUnitaire": 15.50,
    "stockMinimum": 10
}
```

### 4. Enregistrer une entrée de stock

**POST** `http://localhost:8080/api/stock/entree`

```json
{
    "produitId": 1,
    "quantite": 100,
    "prixUnitaire": 15.50,
    "commandeId": 1,
    "dateEntree": "2025-11-03"
}
```

### 5. Obtenir la valorisation du stock

**GET** `http://localhost:8080/api/stock/valorisation`

Réponse exemple :
```json
{
    "methodeValorisation": "CUMP",
    "dateCalcul": "2025-11-03T10:30:00",
    "valorisationTotale": 45750.00,
    "produits": [
        {
            "produitId": 1,
            "nom": "Produit Test",
            "quantiteStock": 150,
            "coutUnitaireMoyenPondere": 15.30,
            "valorisation": 2295.00
        }
    ]
}
```

## Configuration avancée

### Profils Spring

- `dev` : Utilise H2, logs détaillés
- `prod` : Utilise PostgreSQL, logs minimaux
- `test` : Configuration pour les tests

### Variables d'environnement

```bash
# Base de données
DB_URL=jdbc:postgresql://localhost:5432/tricol_db
DB_USERNAME=postgres
DB_PASSWORD=123456

# Port d'écoute
SERVER_PORT=8080

# Méthode de valorisation
STOCK_VALORISATION_METHOD=CUMP
```

## Tests

```bash
# Exécuter tous les tests
mvn test

# Exécuter les tests avec couverture
mvn test jacoco:report

# Tests d'intégration uniquement
mvn failsafe:integration-test
```

## Déploiement

### Création du JAR

```bash
mvn clean package
java -jar target/Gestion-des-Approvisionnements-0.0.1-SNAPSHOT.jar
```

### Docker

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/Gestion-des-Approvisionnements-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## Contribution

1. Fork le projet
2. Créer une branche feature (`git checkout -b feature/nouvelle-fonctionnalite`)
3. Commit les changements (`git commit -am 'Ajout nouvelle fonctionnalité'`)
4. Push la branche (`git push origin feature/nouvelle-fonctionnalite`)
5. Créer une Pull Request

## Résumé de la Configuration

### Fichiers créés et configurés :

#### Configuration
- ✅ `pom.xml` - Dépendances Maven pour Java 17 et Spring Boot 3.2.5
- ✅ `application.properties` - Configuration principale avec H2
- ✅ `application-dev.properties` - Profil développement  
- ✅ `application-java8.properties` - Configuration temporaire pour Java 8

#### Modèle de données
- ✅ `StatutCommande` - Enum avec méthodes utilitaires
- ✅ `TypeMouvement` - Enum pour les mouvements de stock
- ✅ `ValuationMethod` - Enum pour FIFO/CUMP
- ✅ `Fournisseur` - Entité JPA complète avec validations
- ✅ `CommandeFournisseur` - Entité pour les commandes
- ✅ `LigneCommandeFournisseur` - Lignes de commande
- ✅ `Produit` - Entité produit avec gestion stock

#### Base de données
- ✅ Liquibase configuré avec changelog master
- ✅ Script de création des tables (001-initial-schema.xml)
- ✅ Script de données d'exemple (002-sample-data.xml)

#### API REST
- ✅ `AppInfoController` - Informations application et santé
- ✅ `FournisseurController` - CRUD complet des fournisseurs
- ✅ `FournisseurRepository` - Repository avec requêtes personnalisées

#### Documentation
- ✅ Swagger/OpenAPI configuré
- ✅ README complet avec exemples
- ✅ Configuration multi-environnements

### Commandes de démarrage rapide :

```bash
# 1. Avec Java 17 (recommandé)
mvn spring-boot:run

# 2. Avec Java 8 (temporaire) 
mvn spring-boot:run -Dspring.profiles.active=java8

# 3. Tests
mvn test

# 4. Package
mvn clean package
```

### Points d'entrée importants :
- 🏠 **Application** : http://localhost:8080
- 📊 **Swagger UI** : http://localhost:8080/swagger-ui.html  
- 💾 **H2 Console** : http://localhost:8080/h2-console
- 🔍 **Health Check** : http://localhost:8080/api/health
- 📋 **Info App** : http://localhost:8080/api/info

## Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.
