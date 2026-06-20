#  VisApp Famiglia - Backend API

## Vue d'ensemble du Projet

**VisApp Famiglia** est une plateforme complète de gestion accompagnement pour les demandes de visa destinée aux étudiants. Elle propose une solution centralisée pour gérer les dossiers de visa, les documents requis, et faciliter la communication entre étudiants, parents, garants et agents institutionnels.

### Slogan
> Plateforme d'accompagnement pour les demandes de visa - VisApp Famiglia API Backend

---

## Table des Matières

1. [Caractéristiques Principales](#caractéristiques-principales)
2. [Architecture Technique](#architecture-technique)
3. [Stack Technologique](#stack-technologique)
4. [Structure du Projet](#structure-du-projet)
5. [Modules Principaux](#modules-principaux)
6. [Configuration](#configuration)
7. [Démarrage](#démarrage)
8. [Endpoints API](#endpoints-api)
9. [Gestion de Base de Données](#gestion-de-base-de-données)
10. [Fonctionnalités Implémentées](#fonctionnalités-implémentées)
11. [Fonctionnalités Planifiées](#fonctionnalités-planifiées)
12. [Tests](#tests)
13. [Sécurité](#sécurité)

---

##  Caractéristiques Principales

###  Fonctionnalités Actuellement Implémentées

#### 1. **Authentification & Sécurité**
-  Inscription et connexion multi-rôles
-  Authentification JWT (JSON Web Tokens)
-  Gestion des rôles et permissions basée sur Spring Security
-  Hachage sécurisé des mots de passe
-  Support des agents avec codes d'accès spécialisés

#### 2. **Gestion des Profils Étudiants**
-  CRUD complet des profils étudiants
-  Validation de l'âge et détection des mineurs
-  Gestion spécialisée pour les étudiants mineurs
-  Messages d'accueil personnalisés et animés
-  Tableau de bord étudiant avec informations complètes

#### 3. **Gestion des Dossiers de Visa**
-  Création de dossiers avec statut DRAFT
-  Workflow de statut complet : DRAFT → SUBMITTED → IN_REVIEW → APPROVED/REJECTED
-  Assignation des dossiers à des agents
-  Raison de rejet personnalisée
-  Numérotation automatique des dossiers
-  Suivi du cycle de vie complet

#### 4. **Gestion des Documents**
-  Upload de documents multi-formats
-  Gestion des types de documents requis
-  Vérification d'intégrité (hash SHA-256)
-  Statuts de vérification des documents
-  Association documents-dossiers

#### 5. **Gestion des Rôles Utilisateurs**
-  ROLE_ETUDIANT : Utilisateurs principaux, création et gestion de dossiers
-  ROLE_PARENT : Responsables légaux, suivi des dossiers
-  ROLE_GARANT : Accompagnateurs, support pédagogique
-  ROLE_AGENT : Personnels institutionnels, traitement des dossiers
-  ROLE_ADMIN : Administrateurs système, accès complet
-  ROLE_STRUCTURE : Institutions partenaires

#### 6. **Tableau de Bord Administrateur**
-  Statistiques globales (dossiers, utilisateurs)
-  Gestion des utilisateurs
-  Suivi des statuts de dossiers
-  Métriques de performance
-  Gestion des garants et assignations

#### 7. **Système de Notifications**
-  Notifications de base pour événements importants
-  Types de notifications : PREMIUM_AGENT_ASSIGNED, DOSSIER_UPDATE, etc.
-  Statut de lecture des notifications
-  Filtrage par utilisateur

#### 8. **Gestion des Liens Parent-Enfant et Garants**
-  Création de liens parent-enfant
-  Assignation de garants aux dossiers
-  Workflow de validation et approbation
-  Statut d'assignation : PENDING → ACCEPTED/REJECTED

---

##  Architecture Technique

### Architecture en Couches

```
┌─────────────────────────────────────────────────┐
│         API REST (Controllers)                  │
│  ├─ AuthController                              │
│  ├─ StudentController                           │
│  ├─ DossierController                           │
│  ├─ DocumentController                          │
│  ├─ AdminController                             │
│  └─ ...                                         │
├─────────────────────────────────────────────────┤
│         Couche Services (Métier)                │
│  ├─ StudentService                              │
│  ├─ DossierService                              │
│  ├─ DocumentService                             │
│  ├─ NotificationService                         │
│  ├─ UserService                                 │
│  └─ AdminService                                │
├─────────────────────────────────────────────────┤
│      Couche Repositories (Accès aux données)    │
│  ├─ UserRepository                              │
│  ├─ VisaDossierRepository                       │
│  ├─ DocumentRepository                          │
│  ├─ NotificationRepository                      │
│  └─ ...                                         │
├─────────────────────────────────────────────────┤
│         Entités JPA (Modèle de données)         │
│  ├─ User                                        │
│  ├─ VisaDossier                                 │
│  ├─ Document                                    │
│  ├─ Notification                                │
│  └─ ...                                         │
├─────────────────────────────────────────────────┤
│      Configuration & Infrastructure             │
│  ├─ SecurityConfig                              │
│  ├─ ConfigurationOpenApi (Swagger/OpenAPI)      │
│  ├─ ConfigurationDataBase (HikariCP)            │
│  ├─ ConfigurationDarret (Lifecycle)             │
│  └─ ...                                         │
├─────────────────────────────────────────────────┤
│      Base de Données (JPA / Hibernate)          │
│  └─ PostgreSQL / MySQL / H2                     │
└─────────────────────────────────────────────────┘
```

### Principes d'Architecture

- **Séparation des préoccupations** : Controllers → Services → Repositories → Entities
- **Transactionnalité** : Gestion automatique des transactions Spring
- **Sécurité** : Spring Security avec JWT et validation des permissions
- **Documentation API** : OpenAPI 3.0 (Swagger UI automatique)
- **Gestion du cycle de vie** : Démarrage et arrêt propres de l'application

---

## Stack Technologique

### Framework & Dépendances Principales

```
Framework Backend:
├─ Spring Boot 3.x (Framework web principal)
├─ Spring Data JPA (Accès aux données)
├─ Spring Security (Authentification & autorisation)
└─ Spring Web (REST API)

Base de Données:
├─ Hibernate (ORM)
├─ JPA (Persistance)
├─ HikariCP (Pool de connexions)
└─ Flyway/Liquibase (Migrations optionnelles)

Authentification & Sécurité:
├─ JWT (JSON Web Tokens)
├─ Spring Security
└─ BCrypt (Hachage des mots de passe)

Documentation API:
├─ Springdoc OpenAPI (Swagger UI)
├─ OpenAPI 3.0
└─ Swagger UI

Utilitaires:
├─ Lombok (Réduction du boilerplate)
├─ MapStruct (Mapping d'objets)
├─ Jackson (Sérialisation JSON)
└─ Jakarta EE (Annotations JPA/Servlet)

Tests:
├─ JUnit 5
├─ Mockito
└─ TestContainers (optionnel)

Build & Management:
└─ Maven 3.8+ (pom.xml)
```

### Versions Clés

- **Java** : 17+ (LTS recommandée)
- **Spring Boot** : 3.x
- **Maven** : 3.8+

---

## Structure du Projet

```
VistaFamiglia_back-end/
│
├── src/
│   ├── main/
│   │   ├── java/it/vistafamiglia/
│   │   │   ├── VistafamilgiaApplication.java          # Point d'entrée principal
│   │   │   │
│   │   │   ├── auth/                                  # Module Authentification
│   │   │   │   ├── controller/AuthController.java
│   │   │   │   ├── service/AuthService.java
│   │   │   │   ├── dto/LoginRequest.java
│   │   │   │   └── dto/JwtResponse.java
│   │   │   │
│   │   │   ├── user/                                  # Module Utilisateurs
│   │   │   │   ├── entity/User.java
│   │   │   │   ├── entity/RoleName.java
│   │   │   │   ├── repository/UserRepository.java
│   │   │   │   ├── service/UserService.java
│   │   │   │   ├── controller/UserAdminController.java
│   │   │   │   └── dto/UserDto.java
│   │   │   │
│   │   │   ├── student/                               # Module Étudiants
│   │   │   │   ├── entity/StudentProfile.java
│   │   │   │   ├── entity/StudentOnboarding.java
│   │   │   │   ├── controller/StudentController.java
│   │   │   │   ├── service/StudentService.java
│   │   │   │   ├── service/WelcomeService.java
│   │   │   │   ├── dto/StudentProfileDto.java
│   │   │   │   └── mapper/StudentProfileMapper.java
│   │   │   │
│   │   │   ├── dossier/                               # Module Dossiers de Visa
│   │   │   │   ├── entity/VisaDossier.java
│   │   │   │   ├── entity/DossierStatus.java
│   │   │   │   ├── repository/VisaDossierRepository.java
│   │   │   │   ├── service/DossierService.java
│   │   │   │   ├── controller/DossierController.java
│   │   │   │   └── dto/DossierResponse.java
│   │   │   │
│   │   │   ├── document/                              # Module Documents
│   │   │   │   ├── entity/Document.java
│   │   │   │   ├── entity/DocumentType.java
│   │   │   │   ├── entity/DocVerificationStatus.java
│   │   │   │   ├── entity/DocumentAssignment.java
│   │   │   │   ├── repository/DocumentRepository.java
│   │   │   │   ├── service/DocumentService.java
│   │   │   │   ├── controller/DocumentController.java
│   │   │   │   └── dto/DocumentResponse.java
│   │   │   │
│   │   │   ├── notification/                          # Module Notifications
│   │   │   │   ├── entity/Notification.java
│   │   │   │   ├── entity/NotificationType.java
│   │   │   │   ├── entity/PremiumAssignment.java
│   │   │   │   ├── repository/NotificationRepository.java
│   │   │   │   ├── service/NotificationService.java
│   │   │   │   └── dto/NotificationDto.java
│   │   │   │
│   │   │   ├── messaging/                             # Module Messagerie
│   │   │   │   ├── entity/Conversation.java
│   │   │   │   ├── entity/Message.java
│   │   │   │   ├── repository/ConversationRepository.java
│   │   │   │   ├── service/MessagingService.java
│   │   │   │   |── dto/MessageDto.java
│   │   │   │
│   │   │   ├── admin/                                 # Module Administration
│   │   │   │   ├── service/AdminService.java
│   │   │   │   └── controller/AdminController.java
│   │   │   │
│   │   │   ├── parent/                                # Module Parents
│   │   │   │   ├── entity/ParentProfile.java
│   │   │   │   ├── entity/ParentLink.java
│   │   │   │   ├── repository/ParentLinkRepository.java
│   │   │   │   ├── service/ParentLinkService.java
│   │   │   │   └── dto/ParentLinkDto.java
│   │   │   │
│   │   │   ├── guarent/                               # Module Garants
│   │   │   │   ├── entity/GuarantAssignment.java
│   │   │   │   ├── repository/GuarantAssignmentRepository.java
│   │   │   │   └── service/GuarantService.java
│   │   │   │
│   │   │   ├── reference/                             # Module Données de Référence
│   │   │   │   ├── entity/Country.java
│   │   │   │   ├── entity/InstitutionType.java
│   │   │   │   ├── entity/DepartmentType.java
│   │   │   │   ├── repository/
│   │   │   │   ├── controller/ReferenceDataController.java
│   │   │   │   └── dto/
│   │   │   │
│   │   │   └── configuration/                         # Configuration & Infrastructure
│   │   │       ├── ConfigurationOpenApi.java          # OpenAPI/Swagger
│   │   │       ├── ConfigurationDarret.java           # Lifecycle
│   │   │       ├── ConfigurationDataBase.java         # HikariCP
│   │   │       ├── PasswordUpdateListener.java        # Démarrage
│   │   │       ├── MessageService.java                # Messages personnalisés
│   │   │       ├── JwtService.java                    # JWT
│   │   │       └── SecurityConfig.java                # Spring Security
│   │   │
│   │   └── resources/
│   │       ├── application.yaml                       # Configuration Spring (dev)
│   │       ├── application-prod.yaml                  # Surcharge profil production
│   │       ├── application.properties                 # Import du fichier yaml
│   │       ├── banner.txt                             # Banner au démarrage
│   │       └── db/
│   │           └── migration/                         # Scripts Flyway (optionnel)
│   │
│   └── test/
│       └── java/it/vistafamiglia/                     # Tests unitaires & intégration
│
├── pom.xml                                            # Configuration Maven
├── mvnw & mvnw.cmd                                    # Maven Wrapper
├── README.md                                          # Ce fichier
├── GUIDE_DE_TEST_POSTMAN.md                           # Guide de test API
├── Fonctionalitées a implementé.md                    # Checklist des fonctionnalités
└── .gitignore                                         # Fichiers ignorés Git
```

---

##  Modules Principaux

### 1. **Module d'Authentification (auth)**

Gère l'authentification, l'inscription et la génération de JWT.

**Fichiers clés** :
- `AuthController.java` : Endpoints d'authentification
- `JwtService.java` : Génération et validation JWT
- `SecurityConfig.java` : Configuration Spring Security

**Endpoints** :
```
POST   /api/auth/register                # Inscription générique
POST   /api/auth/register/student         # Inscription étudiant
POST   /api/auth/register/parent          # Inscription parent
POST   /api/auth/register/guarantor       # Inscription garant
POST   /api/auth/login                    # Connexion standard
POST   /api/auth/login/agent              # Connexion agent (code spécialisé)
GET    /api/auth/profile                  # Profil de l'utilisateur connecté
```

---

### 2. **Module Utilisateurs (user)**

Gestion des profils utilisateurs et permissions.

**Entités** :
- `User.java` : Entité utilisateur principale
- `RoleName.java` : Énumération des rôles

**Rôles disponibles** :
```
ROLE_ETUDIANT    → Accès fonctionnalités étudiant
ROLE_PARENT      → Accès fonctionnalités parent
ROLE_GARANT      → Accès fonctionnalités garant
ROLE_AGENT       → Accès traitement dossiers
ROLE_STRUCTURE   → Accès gestion institution
ROLE_ADMIN       → Accès administrateur complet
```

**Endpoints** :
```
GET    /api/users                         # Lister tous les utilisateurs (ADMIN)
GET    /api/users/{id}                    # Détails d'un utilisateur
PUT    /api/users/{id}                    # Modifier utilisateur
DELETE /api/users/{id}                    # Supprimer utilisateur
```

---

### 3. **Module Étudiants (student)**

Gestion des profils étudiants et onboarding.

**Entités** :
- `StudentProfile.java` : Profil détaillé étudiant
- `StudentOnboarding.java` : Processus d'onboarding

**Étapes d'onboarding** :
```
1. ACCOUNT_CREATED                    → Compte créé
2. LANGUAGE_CERTIFICATE_PENDING       → Certificat B2 en attente
3. LANGUAGE_CERTIFICATE_VALIDATED     → Certificat B2 validé
4. ONBOARDING_COMPLETED               → Onboarding terminé
```

**Endpoints** :
```
GET    /api/students/minor-status       # Vérification mineur
GET    /api/students/welcome            # Message d'accueil personnalisé
GET    /api/students/profile            # Profil étudiant
POST   /api/students/profile            # Créer profil étudiant
PUT    /api/students/profile            # Mettre à jour profil
GET    /api/students/dashboard          # Tableau de bord étudiant
```

---

### 4. **Module Dossiers de Visa (dossier)**

Gestion complète du cycle de vie des dossiers de visa.

**Entités** :
- `VisaDossier.java` : Dossier de visa
- `DossierStatus.java` : Statut du dossier

**Workflow de Statut** :
```
DRAFT
  ↓ (Soumission par utilisateur)
SUBMITTED
  ↓ (Assignation à agent)
IN_REVIEW
  ├─ (Approbation)
  │ ↓
  │ APPROVED
  │
  └─ (Rejet)
    ↓
    REJECTED
```

**Endpoints** :
```
POST   /api/dossiers                    # Créer dossier
GET    /api/dossiers/{id}               # Récupérer dossier
GET    /api/dossiers                    # Lister dossiers utilisateur
PUT    /api/dossiers/{id}               # Modifier dossier
POST   /api/dossiers/{id}/submit        # Soumettre dossier
GET    /api/dossiers/{id}/progress      # Progression dossier
```

---

### 5. **Module Documents (document)**

Gestion des documents requis pour les dossiers.

**Entités** :
- `Document.java` : Document uploadé
- `DocumentType.java` : Types de documents
- `DocumentAssignment.java` : Association document-dossier
- `DocVerificationStatus.java` : Statut de vérification

**Types de Documents** :
```
PASSPORT              → Passeport
BIRTH_CERTIFICATE     → Certificat de naissance
DIPLOMAS              → Diplômes d'études
LANGUAGE_CERTIFICATE  → Certificat de langue
FINANCIAL_PROOF       → Preuves financières
ACCOMMODATION_PROOF   → Preuves d'hébergement
```

**Statuts de Vérification** :
```
PENDING       → En attente de vérification
VERIFIED      → Vérifié et accepté
REJECTED      → Rejeté, correction nécessaire
```

**Endpoints** :
```
POST   /api/documents                    # Upload document
GET    /api/documents/{id}               # Télécharger document
DELETE /api/documents/{id}               # Supprimer document
GET    /api/dossiers/{id}/documents      # Documents d'un dossier
GET    /api/dossiers/{id}/missing        # Documents manquants
```

---

### 6. **Module Notifications (notification)**

Système de notifications pour événements importants.

**Types de Notifications** :
```
PREMIUM_AGENT_ASSIGNED        → Agent premium assigné
DOSSIER_UPDATE                → Mise à jour dossier
AGENT_ASSIGNED_DOSSIER        → Dossier assigné à agent
AGENT_DOSSIER_APPROVED        → Dossier approuvé
AGENT_DOSSIER_REJECTED        → Dossier rejeté
ADMIN_NEW_DOSSIER             → Nouveau dossier créé
ADMIN_DOSSIER_REVIEWED        → Dossier mis en révision
```

**Endpoints** :
```
GET    /api/notifications                # Notifications utilisateur
GET    /api/notifications/{id}           # Détail notification
POST   /api/notifications/{id}/read      # Marquer comme lu
DELETE /api/notifications/{id}           # Supprimer notification
```

---

### 7. **Module Administration (admin)**

Dashboard administrateur avec statistiques et gestion.

**Statistiques disponibles** :
```
Dossiers :
  - Total
  - Statuts : DRAFT, SUBMITTED, IN_REVIEW, APPROVED, REJECTED

Utilisateurs :
  - Total
  - Par rôle : Étudiants, Parents, Garants, Agents, Admins

Performance :
  - Taux d'approbation
  - Temps moyen de traitement
  - Charge de travail agents
```

**Endpoints** :
```
GET    /api/admin/statistics             # Statistiques globales
GET    /api/admin/statistics/dossiers    # Statistiques dossiers
GET    /api/admin/statistics/users       # Statistiques utilisateurs
GET    /api/admin/students               # Tous les étudiants
GET    /api/admin/students/{id}          # Détails étudiant
GET    /api/admin/guarantors             # Tous les garants
GET    /api/admin/user-info              # Infos administrateur
```

---

### 8. **Module Données de Référence (reference)**

Données statiques utilisées dans les formulaires.

**Données disponibles** :
```
- Pays du monde (Countries)
- Types d'institutions (InstitutionType)
- Types de départements (DepartmentType)
- Niveaux d'éducation (EducationLevel)
- Certificats de langue
```

**Endpoints** :
```
GET    /api/reference/countries           # Tous les pays
GET    /api/reference/institutions        # Types d'institutions
GET    /api/reference/departments         # Types de départements
GET    /api/reference/languages           # Certificats de langue
```

---

##  Configuration

La configuration est dans `src/main/resources/application.yaml` (profil par défaut = développement).
Les valeurs sensibles sont lues depuis des **variables d'environnement** avec un fallback dev.

### Développement (`application.yaml`)

```yaml
server:
  port: 8087

spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/visapp_famiglia_db}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:postgres}
  jpa:
    hibernate:
      ddl-auto: update          # Hibernate construit/maintient le schéma
  sql:
    init:
      mode: always              # charge les seeds (data.sql + test-data.sql) en dev
      encoding: UTF-8           # évite tout mojibake sur les accents
  mail:                         # SMTP — désactivé si SMTP_HOST vide (dégradation gracieuse)
    host: ${SMTP_HOST:}

jwt:
  secret: ${JWT_SECRET}         # OBLIGATOIRE — clé HS256 Base64 (256 bits)
  access-token-ttl-seconds: 86400

app:
  base-url: ${APP_BASE_URL:http://localhost:4200}
  cors:
    allowed-origins: ${APP_CORS_ORIGINS:http://localhost:4200,http://localhost:4201}
```

> Générer une clé JWT : `python -c "import secrets,base64; print(base64.b64encode(secrets.token_bytes(32)).decode())"`

### Production (profil `prod`)

En production on active le profil `prod` (`SPRING_PROFILES_ACTIVE=prod`), qui surcharge via
`application-prod.yaml` : **seuls les seeds de référence (`data.sql`) sont chargés**, pas les
comptes de démo (`test-data.sql`). Toute la config sensible vient de variables d'environnement
(voir `.env.prod.example`) :

```bash
SPRING_PROFILES_ACTIVE=prod
JWT_SECRET=...                  # clé générée (Base64 256 bits)
DB_URL=jdbc:postgresql://localhost:5432/visapp_famiglia_db
DB_USERNAME=visapp
DB_PASSWORD=...                 # mot de passe fort
SMTP_HOST=smtp.gmail.com        # SMTP_PASSWORD = mot de passe d'application Gmail
SMTP_PORT=587
SMTP_USERNAME=...
SMTP_PASSWORD=...
APP_BASE_URL=https://votre-domaine.com
APP_CORS_ORIGINS=https://votre-domaine.com
```

📖 **Guide de déploiement complet (VPS) : voir [`DEPLOYMENT.md`](DEPLOYMENT.md).**

---

##  Démarrage

### Prérequis

- **Java** 17+ (LTS)
- **Maven** 3.8+
- **PostgreSQL** 12+ (ou MySQL 8+)
- **Git**

### Installation Locale

```bash
# 1. Cloner le repository
git clone https://github.com/leodev6/VistaFamiglia_back-end.git
cd VistaFamiglia_back-end

# 2. Créer la base de données
createdb visapp_famiglia_db

# 3. Configurer l'environnement
# Copier .env.example en .env et renseigner au minimum JWT_SECRET
cp .env.example .env

# 4. Compiler le projet
./mvnw clean package -DskipTests

# 5. Démarrer l'application (en chargeant le .env)
#    Bash :        set -a; source .env; set +a; java -jar target/vistafamiglia-0.0.1-SNAPSHOT.jar
#    ou Maven :    ./mvnw spring-boot:run

# 6. Vérifier le démarrage — vous devriez voir :
#  🚀 Application VisApp Famiglia démarrée avec succès !
#  📊 Pool de connexions HikariCP initialisé
```

### Comptes de test (dev uniquement — chargés par `test-data.sql`)

| Rôle | Email | Mot de passe |
|------|-------|--------------|
| Admin | `admin@visapp.test` | `Admin@2026` |
| Agent | `agent01@visapp.test` | `Admin@2026` (+ code secret `Admin@2026`) |
| Étudiants | `etudiant01..20@visapp.test` | `Admin@2026` |
| Parents | `parent01..05@visapp.test` | `Admin@2026` |
| Garants | `garant01..04@visapp.test` | `Admin@2026` |

> ⚠️ Ces comptes ne sont **PAS** chargés en production (profil `prod`). En prod, seul l'admin
> de bootstrap défini dans `data.sql` est créé.

### Démarrage avec Docker (optionnel)

```dockerfile
FROM openjdk:17-jdk
COPY target/vistafamiglia-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
docker build -t vistafamiglia-api .
docker run -p 8087:8087 \
  -e DB_HOST=postgres \
  -e DB_USER=postgres \
  -e DB_PASSWORD=password \
  vistafamiglia-api
```

---

## Endpoints API

### Base URL
```
http://localhost:8087/api
```

### Documentation Swagger/OpenAPI

Accédez à la documentation interactive :
```
Swagger UI  : http://localhost:8087/swagger-ui.html
OpenAPI JSON: http://localhost:8087/v3/api-docs
```

### Exemple de Requête Authentifiée

```bash
# 1. Connexion
curl -X POST http://localhost:8087/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "student@example.com",
    "password": "Password@123"
  }'

# Réponse :
# {
#   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
# }

# 2. Utiliser le token dans les requêtes
curl -X GET http://localhost:8087/api/dossiers \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### Groupes d'Endpoints

#### Authentification (`/api/auth`)
- `POST /register` - Inscription
- `POST /login` - Connexion
- `GET /profile` - Profil utilisateur

#### Étudiants (`/api/students`)
- `GET /minor-status` - Vérifier mineur
- `GET /welcome` - Message d'accueil
- `GET /profile` - Profil étudiant
- `GET /dashboard` - Tableau de bord

#### Dossiers (`/api/dossiers`)
- `POST /` - Créer dossier
- `GET /{id}` - Récupérer dossier
- `GET /` - Lister dossiers
- `POST /{id}/submit` - Soumettre dossier

#### Documents (`/api/documents`)
- `POST /` - Upload document
- `GET /{id}` - Télécharger
- `DELETE /{id}` - Supprimer

#### Notifications (`/api/notifications`)
- `GET /` - Lister notifications
- `POST /{id}/read` - Marquer comme lu

#### Administration (`/api/admin`)
- `GET /statistics` - Statistiques globales
- `GET /students` - Lister étudiants
- `GET /guarantors` - Lister garants

---

## Gestion de Base de Données

### Schéma Principal

```sql
-- Utilisateurs
CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  roles TEXT[] NOT NULL,
  account_activated BOOLEAN DEFAULT TRUE,
  premium_active BOOLEAN DEFAULT FALSE,
  preferred_locale VARCHAR(10),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Dossiers de Visa
CREATE TABLE visa_dossiers (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  dossier_number VARCHAR(50) UNIQUE,
  visa_country VARCHAR(100) NOT NULL,
  status VARCHAR(50) DEFAULT 'DRAFT',
  rejection_reason TEXT,
  assigned_agent_id BIGINT,
  created_at TIMESTAMP NOT NULL,
  submitted_at TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Documents
CREATE TABLE documents (
  id BIGSERIAL PRIMARY KEY,
  file_name VARCHAR(255) NOT NULL,
  document_type VARCHAR(50) NOT NULL,
  file_path VARCHAR(500) NOT NULL,
  file_size BIGINT,
  file_hash VARCHAR(64),
  uploaded_by BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL,
  FOREIGN KEY (uploaded_by) REFERENCES users(id)
);

-- Assignations Documents-Dossiers
CREATE TABLE document_assignments (
  id BIGSERIAL PRIMARY KEY,
  document_id BIGINT NOT NULL,
  dossier_id BIGINT NOT NULL,
  verification_status VARCHAR(50) DEFAULT 'PENDING',
  verified_at TIMESTAMP,
  FOREIGN KEY (document_id) REFERENCES documents(id),
  FOREIGN KEY (dossier_id) REFERENCES visa_dossiers(id)
);

-- Notifications
CREATE TABLE notifications (
  id BIGSERIAL PRIMARY KEY,
  recipient_id BIGINT NOT NULL,
  type VARCHAR(100) NOT NULL,
  title VARCHAR(255) NOT NULL,
  message VARCHAR(1000),
  is_read BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL,
  read_at TIMESTAMP,
  FOREIGN KEY (recipient_id) REFERENCES users(id)
);

-- Profils Parents
CREATE TABLE parent_profiles (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  phone_number VARCHAR(20),
  created_at TIMESTAMP NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Liens Parent-Enfant
CREATE TABLE parent_links (
  id BIGSERIAL PRIMARY KEY,
  parent_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  relationship VARCHAR(50),
  status VARCHAR(50) DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL,
  FOREIGN KEY (parent_id) REFERENCES users(id),
  FOREIGN KEY (student_id) REFERENCES users(id)
);

-- Assignations de Garants
CREATE TABLE guarantor_assignments (
  id BIGSERIAL PRIMARY KEY,
  dossier_id BIGINT NOT NULL,
  guarantor_id BIGINT NOT NULL,
  status VARCHAR(50) DEFAULT 'PENDING',
  assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (dossier_id) REFERENCES visa_dossiers(id),
  FOREIGN KEY (guarantor_id) REFERENCES users(id)
);

-- Assignations Premium
CREATE TABLE premium_assignments (
  id BIGSERIAL PRIMARY KEY,
  dossier_id BIGINT NOT NULL,
  agent_id BIGINT,
  assigned_at TIMESTAMP NOT NULL,
  FOREIGN KEY (dossier_id) REFERENCES visa_dossiers(id),
  FOREIGN KEY (agent_id) REFERENCES users(id)
);

-- Profils Étudiants
CREATE TABLE student_profiles (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  date_of_birth DATE,
  phone_number VARCHAR(20),
  created_at TIMESTAMP NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Onboarding Étudiants
CREATE TABLE student_onboarding (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  current_step VARCHAR(50) DEFAULT 'ACCOUNT_CREATED',
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### Migrations Flyway

```
src/main/resources/db/migration/
├── V1__Initial_schema.sql
├── V2__Add_notifications.sql
├── V3__Add_parent_profiles.sql
├── V4__Add_guarantor_assignments.sql
└── V5__Add_premium_assignments.sql
```

---

##  Fonctionnalités Implémentées

| Fonctionnalité | Statut | Notes |
|---|---|---|
| **Authentification & Sécurité** |  | JWT, Spring Security, BCrypt |
| **Gestion des Profils Étudiants** |  | CRUD, mineurs, validation |
| **Gestion des Dossiers de Visa** |  | Workflow complet, assignation agents |
| **Gestion des Documents** |  | Upload, vérification, hash SHA-256 |
| **Tableau de Bord Administrateur** |  | Statistiques, gestion utilisateurs |
| **Système de Notifications** |  | Types variés, statut lecture |
| **Gestion Parents-Enfants** |  | Liens, validation |
| **Gestion des Garants** |  | Assignation, statuts, validation |
| **Messages Personnalisés** |  | Accueil animé, contexte utilisateur |
| **Onboarding Étudiant** |  | Étapes, certificat B2 |
| **Documentation OpenAPI** |  | Swagger UI intégré |
| **Gestion Cycle de Vie** |  | Démarrage/arrêt propres HikariCP |

---

##  Fonctionnalités Planifiées

### Phase 5 : Forum Communautaire
- [ ] Création et gestion de posts
- [ ] Système de commentaires
- [ ] Modération de contenu
- [ ] Recherche et filtrage

### Phase 6 : Système Avancé de Notifications
- [ ] Notifications par email
- [ ] Notifications SMS
- [ ] Canaux de notification multiples
- [ ] Configurations utilisateur

### Phase 7 : Fonctionnalités Premium
- [ ] Agents assignés premium
- [ ] Support prioritaire
- [ ] Fonctionnalités avancées
- [ ] Gestion des plans

### Phase 8 : Certificats de Langue
- [ ] Gestion certificats de langue
- [ ] Validation des niveaux
- [ ] Gestion des expirations
- [ ] Workflows de validation

### Phase 9 : Audit et Conformité RGPD
- [ ] Logs d'audit détaillés
- [ ] Conformité RGPD
- [ ] Droit à l'oubli
- [ ] Traçabilité des données

### Phase 10 : Tests et Validation
- [ ] Tests unitaires complets
- [ ] Tests d'intégration
- [ ] Tests de charge
- [ ] Tests de sécurité

---

##  Tests

### Exécuter les Tests

```bash
# Tous les tests
./mvnw test

# Tests d'une classe spécifique
./mvnw test -Dtest=StudentServiceTest

# Tests d'intégration uniquement
./mvnw verify

# Avec rapport de couverture
./mvnw test jacoco:report
```

### Guide de Test Postman

Un guide complet est fourni : **[GUIDE_DE_TEST_POSTMAN.md](GUIDE_DE_TEST_POSTMAN.md)**

Il contient :
- Collections Postman pré-configurées
- Exemples de requêtes avec tokens
- Workflows de test complets
- Cas de test par module

### Exemple de Test Unitaire

```java
@SpringBootTest
class StudentServiceTest {
    
    @Autowired
    private StudentService studentService;
    
    @MockBean
    private StudentProfileRepository repository;
    
    @Test
    void testCheckMinorStatus() {
        // Arrange
        User user = User.builder()
            .id(1L)
            .email("student@test.com")
            .build();
        
        // Act
        var result = studentService.checkMinorStatus(user);
        
        // Assert
        assertNotNull(result);
    }
}
```

---

## Sécurité

### Mesures de Sécurité Implémentées

#### 1. **Authentification**
- JWT (JSON Web Tokens) avec signature HS256
- Expiration tokens configurable
- Refresh tokens (optionnel)
- Codes d'accès spécialisés pour agents

#### 2. **Autorisation**
- Rôles basés sur Spring Security
- Annotations `@PreAuthorize` sur endpoints
- Validation granulaire des permissions
- Contrôle d'accès aux ressources

#### 3. **Hachage des Mots de Passe**
- BCrypt avec salt aléatoire
- Mots de passe jamais stockés en clair
- Migration automatique des mots de passe

#### 4. **Protection des Données**
- HTTPS recommandé en production
- CORS configurable
- Validation des entrées
- Échappement des caractères spéciaux

#### 5. **Audit & Traçabilité**
- Timestamps de création/modification
- Logs détaillés des opérations sensibles
- Traçabilité des assignations d'agents
- Historique des modifications dossiers

#### 6. **Gestion des Fichiers**
- Validation du type de fichier
- Vérification de l'intégrité (hash SHA-256)
- Restrictions de taille
- Stockage sécurisé en serveur

### Configuration de Sécurité

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic()
            .and()
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        return http.build();
    }
}
```

### Bonnes Pratiques de Sécurité

1. **Mots de passe** : Min 8 caractères, majuscules, minuscules, chiffres, symboles
2. **Secrets** : Stocker dans les variables d'environnement, jamais en code
3. **HTTPS** : Obligatoire en production
4. **CORS** : Configurer selon domaines autorisés
5. **Rate Limiting** : Implémenter selon besoins
6. **RGPD** : Respecter réglementation données personnelles

---

##  Performance et Optimisation

### Pool de Connexions (HikariCP)

```properties
# Configuration HikariCP
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
```

### Gestion du Cycle de Vie

L'application gère proprement :
-  Initialisation du pool de connexions au démarrage
-  Logs de confirmation de démarrage
-  Arrêt propre des connexions à l'extinction
-  Évite les fuites de connexions

### Optimisations Bases de Données

- Requêtes JPA avec `@Transactional(readOnly = true)`
- Lazy loading des relations
- Eager loading des rôles utilisateur
- Indexation des colonnes clés
- Pagination pour grandes listes

---

## Conventions de Code

### Nommage

```java
// Controllers : suffixe "Controller"
StudentController, DossierController

// Services : suffixe "Service"
StudentService, DossierService

// Repositories : suffixe "Repository"
UserRepository, VisaDossierRepository

// Entités : nom singulier
User, VisaDossier, Document

// DTOs : suffixe "Dto" ou "Request"/"Response"
StudentProfileDto, DossierResponse

// Énumérations : PascalCase
RoleName, DossierStatus, DocumentType
```

### Structure des Méthodes

```java
// Services
@Transactional(readOnly = true)
public List<Entity> getAll() { ... }

@Transactional
public Entity create(CreateRequest req) { ... }

@Transactional
public Entity update(Long id, UpdateRequest req) { ... }

@Transactional
public void delete(Long id) { ... }

// Controllers
@GetMapping("/{id}")
@PreAuthorize("isAuthenticated()")
@Operation(summary = "...", description = "...")
public ResponseEntity<Response> get(@PathVariable Long id) { ... }
```

### Documentation JavaDoc

```java
/**
 * Description courte de la méthode.
 *
 * <p>Description détaillée avec contexte et cas d'usage.</p>
 *
 * @param param1 Description du paramètre
 * @return Description du retour
 * @throws Exception Description de l'exception
 * @author VisApp Team
 * @version 1.0
 */
public ReturnType methodName(ParamType param1) { ... }
```

---

##  Contribution

Pour contribuer au projet :

1. Fork le repository
2. Créer une branche (`git checkout -b feature/amazing-feature`)
3. Commit les changements (`git commit -m 'Add amazing feature'`)
4. Push la branche (`git push origin feature/amazing-feature`)
5. Ouvrir une Pull Request

---

## License

Ce projet est sous licence **MIT License**.

Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

## Équipe

**Développeur Principal** :
- Djouaka Kelefack Lionel (@leodev6)
- Toyem Ryan

**Équipe VisApp** :
- Contact : supportvisapp@gmail.com
- Site : https://visapp.com

---

## Support

Pour les problèmes ou questions :

1. Consulter le guide Postman : [GUIDE_DE_TEST_POSTMAN.md](GUIDE_DE_TEST_POSTMAN.md)
2. Vérifier les logs : `logs/` ou sortie console
3. Contacter l'équipe support : supportvisapp@gmail.com
4. Créer une issue sur GitHub

---

## Roadmap

### Q1 2025
-  Authentification multi-rôles
-  Gestion dossiers & documents
-  Notifications basiques

### Q2 2025
-  Forum communautaire
-  Email notifications
-  Améliorations UI

### Q3 2025
-  Features premium
-  Certificats de langue
-  Conformité RGPD

### Q4 2025
-  Optimisations performance
-  Tests complets
-  Documentation avancée

---

## Remerciements

- **Spring Framework** pour l'excellente architecture
- **Java Community** pour les outils et librairies
- **Contributors** pour leurs retours et améliorations

---

## Changelog

### v1.0.0 (Actuel)
- Authentification JWT
- Gestion dossiers de visa
- Gestion documents
- Notifications
- Dashboard administrateur
- Documentation OpenAPI complète

---

**Dernière mise à jour** : 27 Janvier 2026
**Statut du Projet** : En Développement Actif

---

## Checklist pour Nouvelle Installation

- [ ] Java 17+ installé
- [ ] Maven 3.8+ installé
- [ ] PostgreSQL démarré et base créée
- [ ] `.env` configuré (au minimum `JWT_SECRET`) — voir `application.yaml`
- [ ] `./mvnw clean install` exécuté
- [ ] `./mvnw spring-boot:run` lancé
- [ ] http://localhost:8087/swagger-ui.html accessible
- [ ] Test d'authentification réussi
- [ ] Données de test importées (optionnel)

---


