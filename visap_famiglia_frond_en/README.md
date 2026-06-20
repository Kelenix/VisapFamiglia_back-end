#  Documentation Complète - VisApp Famiglia Frontend

##  Table des matières
1. [Vue d'ensemble](#vue-densemble)
2. [Architecture générale](#architecture-générale)
3. [Structure du projet](#structure-du-projet)
4. [Fonctionnalités principales](#fonctionnalités-principales)
5. [Technologies utilisées](#technologies-utilisées)
6. [Configuration et mise en place](#configuration-et-mise-en-place)
7. [Services](#services)
8. [Authentification et autorisation](#authentification-et-autorisation)
9. [Routes et navigation](#routes-et-navigation)
10. [Composants clés](#composants-clés)
11. [Types d'utilisateurs](#types-dutilisateurs)
12. [Flux de travail](#flux-de-travail)
13. [Gestion des états](#gestion-des-états)
14. [Sécurité](#sécurité)
15. [Déploiement](#déploiement)

---

##  Vue d'ensemble

**VisApp Famiglia** est une plateforme web d'accompagnement à l'immigration étudiante en Italie, développée avec **Angular 20.3.3** et **TypeScript**. C'est un projet **frontend moderne** utilisant les composants standalone d'Angular et l'architecture réactive.

### Objectif principal
Simplifier le processus d'immigration étudiante en Italie en guidant les utilisateurs à travers :
-  La procédure de visa
-  L'admission universitaire
-  La gestion des documents
-  Le suivi en temps réel

### Utilisateurs cibles
- **Étudiants** : candidats à l'immigration en Italie
- **Parents** : tuteurs des candidats
- **Garants** : garants financiers
- **Agents** : personnel de support
- **Administrateurs** : gestion du système

---

## Architecture générale

### Architectu modulaire
```
┌────────────────────────────────────────-┐
│      Composants UI (Standalone)         │
│  (Home, Auth, Dashboard, Admin, etc.)   │
└────────────────────┬────────────────────┘
                     │
┌────────────────────▼────────────────────┐
│   Services (AuthService, StudentService)│
│   (Gestion métier et communication API) │
└────────────────────┬────────────────────┘
                     │
┌────────────────────▼────────────────────┐
│  HttpClient (Communication REST)        │
│  Authorization Headers + Token JWT      │
└────────────────────┬────────────────────┘
                     │
┌────────────────────▼────────────────────┐
│     API Backend (Spring Boot)           │
│  http://localhost:8087/api/v1              │
└─────────────────────────────────────────┘
```

### Principes d'architecture
- **Composants Standalone** : Chaque composant est autonome sans NgModule
- **Services injectables** : Injection de dépendances au niveau root
- **Réactivité RxJS** : Utilisation d'Observables et Subjects
- **Type Safety** : Types TypeScript stricts
- **Guard Protection** : Contrôle d'accès aux routes

---

## Structure du projet

```
visap_famiglia_frond_end/
├── public/                          # Ressources publiques
│   └── assets/                      # Images, icônes, etc.
│
├── src/
│   ├── main.ts                      # Point d'entrée application
│   ├── index.html                   # HTML principal
│   │
│   ├── app/
│   │   ├── app.ts                   # Composant racine
│   │   ├── app.routes.ts            # Routes principales
│   │   ├── app.config.ts            # Configuration Angular
│   │   │
│   │   ├── components/              # Composants réutilisables
│   │   │   ├── home/                # Page d'accueil
│   │   │   ├── header/              # En-tête navigation
│   │   │   ├── footer/              # Pied de page
│   │   │   ├── hero/                # Section héro
│   │   │   ├── services/            # Services offerts
│   │   │   ├── why-choose/          # Avantages
│   │   │   ├── statistics/          # Statistiques
│   │   │   ├── testimonials/        # Témoignages
│   │   │   └── ui/                  # Composants UI génériques
│   │   │
│   │   ├── pages/                   # Pages complètes
│   │   │   ├── auth/
│   │   │   │   ├── login/           # Connexion
│   │   │   │   ├── register/        # Inscription
│   │   │   │   ├── conditions/      # Conditions d'accès
│   │   │   │   └── verify-info/     # Vérification info
│   │   │   │
│   │   │   ├── student/
│   │   │   │   ├── dashboard/       # Tableau de bord étudiant
│   │   │   │   ├── dossier/         # Gestion dossier
│   │   │   │   ├── documents/       # Upload documents
│   │   │   │   └── notifications/   # Notifications
│   │   │   │
│   │   │   ├── admin/
│   │   │   │   ├── admin-dashboard/ # Tableau de bord admin
│   │   │   │   ├── students/        # Gestion étudiants
│   │   │   │   ├── agents/          # Gestion agents
│   │   │   │   ├── admins/          # Gestion admins
│   │   │   │   ├── structures/      # Gestion structures
│   │   │   │   ├── dossiers/        # Gestion dossiers
│   │   │   │   └── create-*/        # Pages de création
│   │   │   │
│   │   │   ├── agent/
│   │   │   │   ├── agent-dashboard/ # Dashboard agent
│   │   │   │   ├── dossiers/        # Dossiers assignés
│   │   │   │   └── documents/       # Vérification docs
│   │   │   │
│   │   │   ├── legal/
│   │   │   │   ├── privacy-policy/  # Politique confidentialité
│   │   │   │   ├── legal-notice/    # Mentions légales
│   │   │   │   └── terms-of-use/    # Conditions utilisation
│   │   │   │
│   │   │   ├── features/            # Fonctionnalités
│   │   │   ├── visa-procedure/      # Procédure visa
│   │   │   ├── university-admission/# Admission universitaire
│   │   │   ├── contact/             # Contact
│   │   │   └── onboarding/          # Onboarding étudiant
│   │   │
│   │   ├── services/                # Services métier
│   │   │   ├── auth.service.ts      # Authentification
│   │   │   ├── student.service.ts   # Gestion étudiants
│   │   │   ├── admin.service.ts     # Gestion administration
│   │   │   ├── agent.service.ts     # Gestion agents
│   │   │   ├── document.service.ts  # Gestion documents
│   │   │   ├── dialog.service.ts    # Dialogues modaux
│   │   │   ├── message.service.ts   # Messages utilisateur
│   │   │   ├── premium.service.ts   # Services premium
│   │   │   ├── subscription.service.ts
│   │   │   └── onboarding.service.ts# Onboarding
│   │   │
│   │   ├── guards/                  # Protections routes
│   │   │   ├── auth.guard.ts        # Authentification requise
│   │   │   ├── student.guard.ts     # Rôle étudiant
│   │   │   └── admin.guard.ts       # Rôle administrateur
│   │   │
│   │   ├── interceptors/            # Intercepteurs HTTP
│   │   │   └── auth.interceptor.ts  # Ajout token JWT
│   │   │
│   │   ├── models/                  # Interfaces TypeScript
│   │   │   ├── user.model.ts
│   │   │   ├── dossier.model.ts
│   │   │   ├── document.model.ts
│   │   │   └── ...
│   │   │
│   │   └── utils/                   # Utilitaires
│   │       └── helpers.ts           # Fonctions d'aide
│   │
│   ├── environments/                # Configurations d'environnement
│   │   ├── environment.ts           # Développement
│   │   └── environment.prod.ts      # Production
│   │
│   └── styles/                      # Styles globaux
│       └── main.css
│
├── angular.json                     # Configuration Angular CLI
├── tsconfig.json                    # Configuration TypeScript
├── package.json                     # Dépendances npm
├── package-lock.json
├── INTEGRATION_GUIDE.md             # Guide d'intégration
├── PERSONALISATION_ACCUEIL.md       # Personnalisation page d'accueil
└── README.md                        # README standard
```

---

##  Fonctionnalités principales

### Authentification et Autorisation
-  Inscription multi-rôle (Étudiant, Parent, Garant, Agent, Admin)
-  Connexion avec JWT
-  Gestion des rôles et permissions
-  Persistance de session (localStorage)
-  Protection des routes

###  Gestion des dossiers
-  Création et suivi de dossiers d'admission
-  Statuts multiples : en attente, en révision, approuvé, rejeté
-  Assignation aux agents
-  Historique et commentaires

### Gestion des documents
-  Upload de documents (acte de naissance, certificats, diplômes, etc.)
-  Vérification par les agents
-  Statuts document : soumis, en révision, approuvé, rejeté
-  Support de multiples formats

### Gestion des utilisateurs
-  Profil utilisateur détaillé
-  Dashboard personnalisé par rôle
-  Gestion des contacts (parents, garants)
-  Historique des actions

### Communication
-  Notifications en temps réel
-  Système de messages
-  Alertes statut dossier
-  Support multilingue (FR, IT, EN, AR)

### Onboarding
-  Processus d'intégration progressif
-  Vérification certificats de langue (B2)
-  Accès contrôlé au dashboard
-  Messages personnalisés selon l'état

### Services premium
-  Accès à services supplémentaires
-  Paiement via Stripe
-  Historique des paiements

### Administration
-  Gestion complète des utilisateurs
-  Création d'agents et administrateurs
-  Gestion des structures institutionnelles
-  Statistiques globales
-  Validation des documents
-  Audit trail

---

## Technologies utilisées

### Framework principal
- **Angular 20.3.3** : Framework frontend moderne
- **TypeScript 5.x** : Langage typé et sûr

### Dépendances principales
```json
{
  "@angular/animations": "^20.3.3",
  "@angular/common": "^20.3.3",
  "@angular/compiler": "^20.3.3",
  "@angular/core": "^20.3.3",
  "@angular/forms": "^20.3.3",
  "@angular/platform-browser": "^20.3.3",
  "@angular/platform-browser-dynamic": "^20.3.3",
  "@angular/router": "^20.3.3",
  "rxjs": "~7.8.0",
  "tslib": "^2.3.0",
  "zone.js": "~0.15.0"
}
```

### Outils de développement
- **Angular CLI 20.3.3** : Scaffolding et build
- **Karma** : Tests unitaires
- **Jasmine** : Framework de test
- **TypeScript Compiler** : Compilation

### Styles
- **CSS3** : Stylisation moderne
- **Flexbox/Grid** : Mise en page responsive
- **SCSS** (si configuré) : Préprocesseur CSS

### HTTP et Communication
- **HttpClient** : Communication REST
- **Interceptors** : Middleware HTTP
- **JWT** : Token-based authentication

---

##  Configuration et mise en place

### Prérequis
- Node.js 18+ et npm 9+
- Angular CLI 20.3.3
- Backend API accessible

### Installation

```bash
# 1. Cloner le repository
git clone https://github.com/leodev6/visap_famiglia_frond_end.git
cd visap_famiglia_frond_end

# 2. Installer les dépendances
npm install

# 3. Configurer l'environnement
# Éditer src/environments/environment.ts
# Définir apiUrl vers votre backend
```

### Configuration de l'environnement

`apiUrl` est **relatif** (`/api/v1`) : le front appelle toujours la même origine que celle qui le
sert. En dev, le proxy Angular (`proxy.conf.json`) redirige `/api` vers le backend ; en prod,
nginx fait la même chose. Aucun domaine codé en dur → fonctionne sur n'importe quelle IP/domaine.

```typescript
// src/environments/environment.ts (développement)
export const environment = {
  production: false,
  apiUrl: '/api/v1',
  appName: 'VisApp Famiglia',
  version: '1.0.0'
};
```

```typescript
// src/environments/environment.prod.ts (production)
export const environment = {
  production: true,
  apiUrl: '/api/v1',
  appName: 'VisApp Famiglia',
  version: '1.0.0'
};
```

```json
// proxy.conf.json — redirige /api vers le backend pendant le dev
{ "/api": { "target": "http://localhost:8087", "secure": false, "changeOrigin": true } }
```

### Démarrage du serveur de développement

```bash
# Démarrer le serveur avec le proxy vers le backend (port 8087)
ng serve --proxy-config proxy.conf.json

# L'application est accessible à http://localhost:4200
```

### Build pour la production

```bash
# Build optimisé
ng build --configuration production

# Les fichiers sont générés dans dist/
```

### Tests

```bash
# Tests unitaires
ng test

# Tests end-to-end
ng e2e

# Tests avec couverture
ng test --code-coverage
```

---

## Services

### AuthService
**Rôle** : Gestion de l'authentification et des utilisateurs

```typescript
// Méthodes principales
login(credentials: LoginRequest): Observable<JwtResponse>
loginAgent(credentials: LoginRequest, secretCode: string): Observable<JwtResponse>

registerStudent(data: StudentRegisterRequest): Observable<JwtResponse>
registerParent(data: ParentRegisterRequest): Observable<JwtResponse>
registerGuarantor(data: GuarantorRegisterRequest): Observable<JwtResponse>

getCurrentUser(): Observable<UserDto>
getCurrentUserValue(): UserDto | null
refreshUser(): Observable<UserDto>

isAuthenticated(): boolean
hasRole(role: string): boolean
isStudent(): boolean
isParent(): boolean
isGuarantor(): boolean
isAdmin(): boolean
isAgent(): boolean

logout(): void
getToken(): string | null
getAuthHeaders(): HttpHeaders
```

**Stockage** : Token JWT en localStorage sous la clé `token`

### StudentService
**Rôle** : Gestion des données étudiants

```typescript
// Méthodes principales
getProfile(): Observable<StudentProfile>
checkMinorStatus(): Observable<MinorStatusResponse>
getWelcomeMessage(): Observable<WelcomeMessage>
getDashboard(): Observable<StudentDashboard>
getNotifications(): Observable<NotificationDto[]>
// ... autres méthodes
```

### AdminService
**Rôle** : Gestion administrative complète

```typescript
// Gestion des étudiants
getStudents(): Observable<StudentDto[]>
getStudentById(id: number): Observable<StudentDto>

// Gestion des agents
getAgents(): Observable<AgentDto[]>
createAgent(agent: AgentCreationRequest): Observable<AgentDto>
updateAgent(id: number, agent: AgentDto): Observable<AgentDto>
deleteAgent(id: number): Observable<void>

// Gestion des dossiers
getDossiers(): Observable<DossierDto[]>
getDossierById(id: number): Observable<DossierDto>
approveDossier(id: number): Observable<void>
rejectDossier(id: number, reason: string): Observable<void>

// Gestion des structures
getStructures(): Observable<InstitutionDto[]>
createStructure(structure: InstitutionDto): Observable<InstitutionDto>

// Gestion des administrateurs
getAdmins(): Observable<AdminDto[]>
createAdmin(admin: AdminCreationRequest): Observable<AdminDto>

// Statistiques
getGlobalStatistics(): Observable<GlobalStatistics>
```

### DocumentService
**Rôle** : Gestion des documents

```typescript
getAllDocuments(): Observable<DocumentResponse[]>
getDocumentById(id: number): Observable<DocumentResponse>
uploadDocument(formData: FormData): Observable<DocumentResponse>
verifyDocument(docId: number, request: VerifyDocumentRequest): Observable<void>
deleteDocument(id: number): Observable<void>
```

**Types de documents supportés** :
- Acte de naissance (BIRTH_CERTIFICATE)
- Certificat de langue (LANGUAGE_CERTIFICATE)
- Admission/Préinscription universitaire (ADMISSION_RIEPILOGO)
- Relevé académique (ACADEMIC_TRANSCRIPT)
- Justificatifs bancaires (BANK_STATEMENTS)
- Preuve de logement (ACCOMMODATION_PROOF)
- Preuve de résidence (RESIDENCE_PROOF)
- Assurance santé (HEALTH_INSURANCE)
- Support visa (VISA_SUPPORTING_DOC)
- Passeport (PASSPORT)
- Diplôme (DIPLOMA)
- Preuve financière (FINANCIAL_PROOF)
- Certificat médical (MEDICAL_CERTIFICATE)
- Casier judiciaire (CRIMINAL_RECORD)
- Autre (OTHER)

### AgentService
**Rôle** : Gestion des fonctionnalités agent

```typescript
getDashboard(): Observable<AgentDashboard>
getPendingDossiers(): Observable<DossierResponse[]>
getInReviewDossiers(): Observable<DossierResponse[]>
getProcessedDossiers(): Observable<DossierResponse[]>
getAllDossiers(): Observable<DossierResponse[]>
getAssignedDossiers(): Observable<DossierResponse[]>
getAvailableDossiers(): Observable<DossierResponse[]>
assignDossier(dossierId: number): Observable<any>
getDocumentsPendingVerification(): Observable<DocumentResponse[]>
```

### DialogService
**Rôle** : Gestion des dialogues modaux

```typescript
openConfirmDialog(message: string): Promise<boolean>
openInfoDialog(title: string, message: string): Promise<void>
```

### MessageService
**Rôle** : Notifications utilisateur

```typescript
showSuccess(message: string): void
showError(message: string): void
showInfo(message: string): void
showWarning(message: string): void
```

### PremiumService
**Rôle** : Services premium et paiements

```typescript
getServices(): PremiumServiceData[]
getServiceById(serviceId: string): PremiumServiceData | undefined
serviceExists(serviceId: string): boolean
getPopularServices(): PremiumServiceData[]
getServicesByPriceRange(min: number, max: number): PremiumServiceData[]
redirectToPayment(serviceId: string): void
```

### OnboardingService
**Rôle** : Processus d'onboarding

```typescript
getOnboardingStatus(): Observable<OnboardingStatus>
checkDashboardAccess(): Observable<DashboardAccess>
submitB2Certificate(data: B2CertificateRequest): Observable<OnboardingStatus>
validateB2Certificate(userId: number, notes: string): Observable<any>
getOnboardingStats(): Observable<OnboardingStats>
```

---

## Authentification et autorisation

### Flux d'authentification

#### 1️ Inscription

```
RegisterComponent
    ↓
VerifyInfoComponent (Vérification info)
    ↓
AuthService.registerStudent() / registerParent() / registerGuarantor()
    ↓
POST /api/auth/register/{type}
    ↓
JWT Token stocké en localStorage
    ↓
Redirection vers Dashboard/Onboarding
```

#### 2️ Connexion

```
LoginComponent
    ↓
AuthService.login() ou loginAgent()
    ↓
POST /api/auth/login
    ↓
JWT Token stocké en localStorage
    ↓
AuthService charge utilisateur
    ↓
Redirection selon rôle
```

#### 3 Maintien de session

- Token stocké en localStorage
- Vérifié au démarrage de l'app
- Rechargement utilisateur depuis API
- Vérification expiration token

### Rôles et permissions

| Rôle | Description | Accès |
|------|-------------|-------|
| **ÉTUDIANT** | Candidat à l'immigration | Dashboard, Dossiers, Documents, Onboarding |
| **PARENT** | Tuteur étudiant | Suivi enfant, Documents |
| **GARANT** | Garant financier | Dossiers financiers, Documents |
| **AGENT** | Personnel de support | Dashboard agent, Vérification docs, Dossiers assignés |
| **ADMIN** | Administrateur système | Gestion complète, Statistiques |

### Guards de route

#### AuthGuard
Vérifie que l'utilisateur est authentifié

```typescript
export class AuthGuard implements CanActivate {
  canActivate(): boolean {
    return this.authService.isAuthenticated();
  }
}
```

#### StudentGuard
Vérifie le rôle étudiant ET l'accès au dashboard

```typescript
export class StudentGuard implements CanActivate {
  canActivate(): Observable<boolean> {
    // Vérification rôle
    if (!this.authService.isStudent()) return of(false);
    
    // Vérification accès dashboard (B2 validé)
    return this.onboardingService.checkDashboardAccess();
  }
}
```

#### AdminGuard
Vérifie le rôle administrateur

```typescript
export class AdminGuard implements CanActivate {
  canActivate(): boolean {
    return this.authService.isAuthenticated() && 
           this.authService.hasRole('ROLE_ADMIN');
  }
}
```

### JWT Token Structure

```
header.payload.signature

Payload exemple :
{
  "sub": "user@example.com",
  "exp": 1234567890,
  "iat": 1234567800,
  "roles": ["ROLE_ETUDIANT"]
}
```

---

## Routes et navigation

### Routes publiques

| Route | Composant | Description |
|-------|-----------|-------------|
| `/` | HomeComponent | Page d'accueil |
| `/login` | LoginComponent | Connexion |
| `/register` | RegisterComponent | Inscription |
| `/conditions` | ConditionsComponent | Conditions d'accès |
| `/features` | FeaturesComponent | Fonctionnalités |
| `/privacy-policy` | PrivacyPolicyComponent | Politique confidentialité |
| `/legal-notice` | LegalNoticeComponent | Mentions légales |
| `/terms-of-use` | TermsOfUseComponent | Conditions utilisation |
| `/contact` | ContactComponent | Contact |
| `/visa-procedure` | VisaProcedureComponent | Procédure visa |
| `/university-admission` | UniversityAdmissionComponent | Admission universitaire |

### Routes protégées (Étudiants)

| Route | Composant | Guard | Description |
|-------|-----------|-------|-------------|
| `/onboarding` | OnboardingComponent | AuthGuard, StudentGuard | Onboarding initial |
| `/student/dashboard` | StudentDashboardComponent | AuthGuard, StudentGuard | Dashboard étudiant |
| `/student/notifications` | NotificationsComponent | AuthGuard, StudentGuard | Notifications |
| `/student/dossier/:id` | StudentDossierComponent | AuthGuard, StudentGuard | Détails dossier |
| `/student/documents` | StudentDocumentsComponent | AuthGuard, StudentGuard | Gestion documents |

### Routes protégées (Admin)

| Route | Composant | Guard | Description |
|-------|-----------|-------|-------------|
| `/admin/dashboard` | AdminDashboardComponent | AuthGuard, AdminGuard | Dashboard admin |
| `/admin/students` | StudentsComponent | AuthGuard, AdminGuard | Gestion étudiants |
| `/admin/agents` | AdminAgentsComponent | AuthGuard, AdminGuard | Gestion agents |
| `/admin/admins` | AdminAdminsComponent | AuthGuard, AdminGuard | Gestion administrateurs |
| `/admin/structures` | AdminStructuresComponent | AuthGuard, AdminGuard | Gestion structures |
| `/admin/dossiers` | AdminDossiersComponent | AuthGuard, AdminGuard | Gestion dossiers |
| `/admin/create-agent` | CreateAgentComponent | AuthGuard, AdminGuard | Créer agent |
| `/admin/create-admin` | CreateAdminComponent | AuthGuard, AdminGuard | Créer admin |
| `/admin/create-structure` | CreateStructureComponent | AuthGuard, AdminGuard | Créer structure |

### Routes protégées (Agents)

| Route | Composant | Guard | Description |
|-------|-----------|-------|-------------|
| `/agent/dashboard` | AgentDashboardComponent | AuthGuard, AgentGuard | Dashboard agent |
| `/agent/dossiers` | AgentDossiersComponent | AuthGuard, AgentGuard | Dossiers assignés |
| `/agent/documents` | AgentDocumentsComponent | AuthGuard, AgentGuard | Vérification docs |

---

## Composants clés

### HomeComponent
**Rôle** : Composant principal de la page d'accueil
**Enfants** :
- HeaderComponent
- HeroComponent
- ServicesComponent
- WhyChooseComponent
- StatisticsComponent
- TestimonialsComponent
- FooterComponent

### HeroComponent
**Rôle** : Section héro personnalisée selon l'utilisateur
**Fonctionnalités** :
- Affichage des messages personnalisés
- Boutons d'action contextuels
- Réactivité utilisateur authentifié/non authentifié

```typescript
// Messages selon l'utilisateur
Non authentifié: "Votre avenir en Italie commence ici"
Étudiant: "Bienvenue [Prénom] !"
Parent: "Suivi de votre enfant"
Agent: "Tableau de bord agent"
Admin: "Administration système"
```

### StudentDashboardComponent
**Rôle** : Tableau de bord personnel étudiant
**Fonctionnalités** :
- Affichage profil étudiant
- Statut dossiers
- Notifications récentes
- Documents
- Onboarding

### AdminDashboardComponent
**Rôle** : Tableau de bord administrateur
**Fonctionnalités** :
- Statistiques globales
- Gestion utilisateurs
- Gestion dossiers
- Audit

### StudentDossierComponent
**Rôle** : Gestion des dossiers étudiants
**Fonctionnalités** :
- Création dossier
- Upload documents
- Suivi statut
- Historique

### AdminDossiersComponent
**Rôle** : Gestion administrative des dossiers
**Fonctionnalités** :
- Visualisation tous dossiers
- Filtrage/Tri
- Approbation/Rejet
- Assignation aux agents
- Commentaires

### DialogComponent
**Rôle** : Dialogues modaux personnalisés
**Utilisation** :
```typescript
this.dialogService.openConfirmDialog(
  'Êtes-vous sûr ?'
).then(result => {
  if (result) {
    // Action confirmée
  }
});
```

---

##  Types d'utilisateurs

### 1. Étudiant (ROLE_ETUDIANT)

**Accès** :
- Dashboard personnel
- Gestion dossiers
- Upload documents
- Notifications
- Dossier personnel

**Workflow** :
```
Inscription → Vérification email → Onboarding → Dashboard → Upload docs → Suivi
```

**États Onboarding** :
- Pas de B2 → Redirection `/onboarding`
- B2 en attente → Page d'attente
- B2 validé → Accès dashboard complet

### 2. Parent (ROLE_PARENT)

**Accès** :
- Suivi enfant(s)
- Documents enfants
- Notifications

**Fonctionnalités** :
- Voir le profil étudiant
- Consulter les dossiers
- Accéder aux documents

### 3. Garant (ROLE_GARANT)

**Accès** :
- Gestion dossiers financiers
- Documents financiers
- Vérifications

**Fonctionnalités** :
- Télécharger justificatifs
- Consulter le dossier financier
- Signer documents

### 4. Agent (ROLE_AGENT)

**Accès** :
- Dashboard agent
- Dossiers assignés
- Vérification documents
- Tous les dossiers (lecture)

**Fonctionnalités** :
```typescript
// Dashboard
- Nombre dossiers en attente
- Documents à vérifier
- Dossiers assignés

// Gestion dossiers
- Visualiser tous les dossiers
- Filtrer par statut
- Assigner dossier à soi
- Ajouter commentaires

// Vérification docs
- Visualiser documents
- Approuver/Rejeter
- Ajouter notes
```

### 5. Administrateur (ROLE_ADMIN)

**Accès complet** :
- Gestion utilisateurs (étudiants, parents, garants)
- Gestion agents
- Gestion administrateurs
- Gestion structures institutionnelles
- Gestion dossiers
- Statistiques globales

**Fonctionnalités** :
```typescript
// Étudiants
- Visualiser tous
- Consulter détails
- Valider documents
- Débloquer dashboard

// Agents
- Créer agents
- Modifier agents
- Supprimer agents
- Assigner dossiers

// Administrateurs
- Créer administrateurs
- Modifier permissions
- Consulter logs

// Structures
- Créer structures
- Modifier structures
- Supprimer structures

// Dossiers
- Visualiser tous
- Approuver
- Rejeter
- Commenter
```

---

##  Flux de travail

### Flux d'inscription complet

```
1. Sélection du type (Étudiant/Parent/Garant)
   ↓
2. Remplissage du formulaire d'inscription
   RegisterComponent
   - Email
   - Mot de passe
   - Prénom/Nom
   - Informations spécifiques au type
   ↓
3. Vérification des conditions
   ConditionsComponent
   - Acceptation conditions
   - Acceptation politique confidentialité
   ↓
4. Vérification des informations
   VerifyInfoComponent
   - Révision des données
   - Correction si nécessaire
   ↓
5. Soumission
   AuthService.registerStudent/Parent/Guarantor()
   ↓
6. Création du compte (Backend)
   POST /api/auth/register/{type}
   ↓
7. Réception du JWT Token
   localStorage.setItem('token', response.token)
   ↓
8. Redirection
   - Étudiant : /onboarding (ou /student/dashboard si B2 validé)
   - Parent : /parent/children
   - Garant : /guarantor/dossiers
```

### Flux d'onboarding étudiant

```
1. Accès à /onboarding
   OnboardingComponent
   ↓
2. Vérification statut onboarding
   OnboardingService.getOnboardingStatus()
   ↓
3. Selon le statut :
   
   ✗ Pas de B2 :
   - Affichage formulaire upload B2
   - Sélection type certificat (Cambridge, DELF, etc.)
   - Upload certificat
   - Soumission
   
     B2 en attente :
   - Page d'attente avec message
   - Bouton rafraîchir
   - Vérification périodique (polling)
   
    B2 validé :
   - Redirection vers /student/dashboard
   - Accès complet au dashboard

4. Communication Backend
   OnboardingService.submitB2Certificate()
   POST /api/onboarding/b2-certificate
```

### Flux de gestion de dossier

#### Côté étudiant
```
1. Création du dossier
   StudentDossierComponent
   - Création initiale du dossier
   ↓
2. Upload des documents
   - Catégorisation des documents
   - Upload par type
   DocumentService.uploadDocument()
   ↓
3. Soumission
   - Validation des documents requis
   - Soumission complète
   ↓
4. Suivi
   - Visualisation du statut
   - Notifications des changements
   - Accès aux retours agents/admin
```

#### Côté agent
```
1. Consultation dossiers
   AgentService.getPendingDossiers()
   ↓
2. Assignation dossier
   AgentService.assignDossier(dossierId)
   ↓
3. Vérification documents
   - Visualisation documents soumis
   - Approbation/Rejet par type
   - Ajout notes
   DocumentService.verifyDocument()
   ↓
4. Passage au status suivant
   - Documents approuvés → En révision
   - Documents rejetés → Retour étudiant
```

#### Côté admin
```
1. Visualisation
   AdminDossiersComponent
   - Tous les dossiers de tous les utilisateurs
   ↓
2. Filtrage
   - Par statut
   - Par assigné
   - Par date
   ↓
3. Actions
   - Approbation finale
   - Rejet définitif
   - Réassignation
   - Commentaires
   ↓
4. Statistiques
   AdminDashboardComponent
   - Nombre total dossiers
   - Dossiers par statut
   - Documents en attente
```

---

## Gestion des états

### BehaviorSubject pour réactivité

```typescript
// AuthService
private currentUserSubject = new BehaviorSubject<UserDto | null>(null);
public currentUser$ = this.currentUserSubject.asObservable();

// Utilisation dans les composants
constructor(private authService: AuthService) {
  this.currentUser$ = this.authService.currentUser$;
}
```

### RxJS Operators

```typescript
// tap : Pour les effets secondaires (logs, stockage)
login().pipe(
  tap(response => localStorage.setItem('token', response.token))
)

// map : Transformation de données
getUsers().pipe(
  map(users => users.filter(u => u.active))
)

// catchError : Gestion erreurs
getProfile().pipe(
  catchError(error => {
    console.error(error);
    return of(null);
  })
)

// switchMap : Chaînage observable
selectUser(id).pipe(
  switchMap(user => this.getDossiers(user.id))
)
```

---

##  Sécurité

### Authentification JWT

- Token stocké en **localStorage**
- Incluable dans les headers via **AuthInterceptor**
- Vérification d'expiration côté client

```typescript
// Vérification token valide
isAuthenticated(): boolean {
  const token = this.getToken();
  if (!token) return false;

  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    const currentTime = Date.now() / 1000;
    return payload.exp > currentTime;
  } catch {
    return false;
  }
}
```

### HttpInterceptor

Ajoute automatiquement le token à toutes les requêtes :

```typescript
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const token = this.authService.getToken();
    if (token) {
      req = req.clone({
        setHeaders: { Authorization: `Bearer ${token}` }
      });
    }
    return next.handle(req);
  }
}
```

### Protection des données sensibles

-  Pas de stockage de mots de passe
-  Pas de données sensibles en localStorage
-  HTTPS obligatoire en production
-  Validation côté client et serveur
-  CORS configuré correctement

### Validation des entrées

- Validation TypeScript strict
- Validation formulaires Angular
- Vérification types réponses API
- Gestion des erreurs HTTP

---

## Déploiement

> 📖 **Procédure de déploiement complète (VPS, backend + frontend + nginx + HTTPS) :
> voir [`../DEPLOYMENT.md`](../DEPLOYMENT.md) à la racine du projet.**

### Build production

```bash
# Build optimisé avec AOT compilation
ng build --configuration production

# Résultat dans dist/visap_famiglia_frond_end/browser/
# (à copier dans /var/www/visapp sur le serveur)
```

### Configuration serveur

#### Nginx (front statique + proxy API)

```nginx
server {
    listen 80;
    server_name votre-domaine.com;   # ou l'IP du VPS
    client_max_body_size 12M;        # autorise les uploads de documents (10 Mo)

    root /var/www/visapp;
    index index.html;

    location /api/ {
        proxy_pass http://127.0.0.1:8087;   # backend Spring Boot
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location / {
        try_files $uri $uri/ /index.html;   # routage Angular (SPA)
    }
}
```

#### Apache

```apache
<VirtualHost *:80>
    ServerName visappfamiglia.com
    DocumentRoot /var/www/visapp/dist

    <Directory /var/www/visapp/dist>
        RewriteEngine On
        RewriteBase /
        RewriteRule ^index\.html$ - [L]
        RewriteCond %{REQUEST_FILENAME} !-f
        RewriteCond %{REQUEST_FILENAME} !-d
        RewriteRule . /index.html [L]
    </Directory>

    ProxyPreserveHost On
    ProxyPass /api http://localhost:8087/api/v1
    ProxyPassReverse /api http://localhost:8087/api/v1

    Redirect permanent / https://visappfamiglia.com/
</VirtualHost>
```

### Variables d'environnement

Le **front n'a aucune variable d'environnement à définir** (`apiUrl` est relatif).
Les variables de production concernent uniquement le **backend** — voir `.env.prod.example`
et [`../DEPLOYMENT.md`](../DEPLOYMENT.md).

### Déploiement Docker

```dockerfile
# Dockerfile
FROM node:18-alpine AS build

WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build -- --configuration production

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Docker Compose

```yaml
version: '3.8'
services:
  frontend:
    build: .
    ports:
      - "80:80"
    environment:
      - API_URL=http://localhost:8087/api/v1
    depends_on:
      - backend

  backend:
    image: backend:latest
    ports:
      - "8080:8080"
    environment:
      - DATABASE_URL=postgresql://...
```

---

##  Statistiques du projet

- **Langage** : TypeScript
- **Framework** : Angular 20.3.3
- **Composants** : ~50+ composants standalone
- **Services** : ~10 services métier
- **Routes** : ~30+ routes
- **Taille repo** : ~556 KB
- **Créé** : 4 octobre 2025
- **Dernière mise à jour** : 8 novembre 2025

---

##  Fichiers importants

### Guides d'intégration
- **INTEGRATION_GUIDE.md** : Guide détaillé d'intégration frontend-backend
- **PERSONALISATION_ACCUEIL.md** : Personnalisation de la page d'accueil

### Configuration
- **angular.json** : Configuration Angular CLI
- **tsconfig.json** : Configuration TypeScript
- **package.json** : Dépendances et scripts npm

---

##  Contribution

1. Créer une branche feature
2. Faire les modifications
3. Commiter avec messages clairs
4. Pousser et créer une Pull Request
5. Code review et merge

---

##  Support et contact

Pour plus d'informations :
-  Email : contact@visappfamiglia.com
-  Message : Page contact du site
-  Documentation : INTEGRATION_GUIDE.md

---

##  Licence

À définir selon la configuration du projet

---

**Dernière mise à jour** : 27 janvier 2026
**Version** : 1.0.0
