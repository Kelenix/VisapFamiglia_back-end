# Guide d'intégration Frontend-Backend

## Vue d'ensemble

Ce guide explique comment l'application frontend Angular communique avec le backend Spring Boot pour implémenter le système d'onboarding avec validation du diplôme B2.

## Architecture

### Backend (Spring Boot)
- **Port**: 8080
- **Base URL**: `http://localhost:8080/api`
- **Authentification**: JWT
- **Base de données**: H2 (développement)

### Frontend (Angular)
- **Port**: 4200
- **URL**: `http://localhost:4200`
- **Services**: AuthService, OnboardingService, StudentService

## Flux d'authentification

### 1. Inscription
```
RegisterComponent → VerifyInfoComponent → AuthService.registerStudent()
```

**APIs utilisées:**
- `POST /api/auth/register/student` - Inscription étudiant
- `POST /api/auth/register/parent` - Inscription parent
- `POST /api/auth/register/guarantor` - Inscription garant

### 2. Connexion
```
LoginComponent → AuthService.login() → Redirection selon le rôle
```

**APIs utilisées:**
- `POST /api/auth/login` - Connexion
- `GET /api/auth/info-profile` - Profil utilisateur

## Processus d'onboarding

### 1. Initialisation
Lors de l'inscription d'un étudiant, le système :
1. Crée le compte utilisateur
2. Initialise le processus d'onboarding (`ACCOUNT_CREATED`)
3. Redirige vers `/onboarding`

### 2. Validation B2
L'étudiant doit soumettre son diplôme B2 :
1. Accès à `/onboarding` (bloqué si pas de B2)
2. Soumission du diplôme via `OnboardingService.submitB2Certificate()`
3. Statut passe à `LANGUAGE_CERTIFICATE_PENDING`

**APIs utilisées:**
- `GET /api/student/onboarding/status` - Statut d'onboarding
- `POST /api/student/onboarding/submit-b2-certificate` - Soumission B2
- `GET /api/student/onboarding/dashboard-access` - Vérification accès

### 3. Validation administrative
L'administrateur valide le diplôme :
1. `POST /api/student/onboarding/validate-b2-certificate/{userId}`
2. Statut passe à `ONBOARDING_COMPLETED`
3. L'étudiant peut accéder au dashboard complet

## Contrôle d'accès

### Guards Angular
- **AuthGuard**: Vérifie l'authentification
- **StudentGuard**: Vérifie le rôle étudiant et l'accès au dashboard

### Logique métier
- **Pas de B2** = Redirection vers `/onboarding` avec message
- **B2 en attente** = Page d'attente avec actualisation
- **B2 validé** = Accès complet au dashboard

## Services Angular

### AuthService
```typescript
// Connexion
login(credentials: LoginRequest): Observable<JwtResponse>

// Inscription
registerStudent(data: StudentRegisterRequest): Observable<JwtResponse>
registerParent(data: ParentRegisterRequest): Observable<JwtResponse>
registerGuarantor(data: GuarantorRegisterRequest): Observable<JwtResponse>

// Gestion utilisateur
getCurrentUser(): Observable<UserDto>
isAuthenticated(): boolean
hasRole(role: string): boolean
logout(): void
```

### OnboardingService
```typescript
// Statut d'onboarding
getOnboardingStatus(): Observable<OnboardingStatus>
checkDashboardAccess(): Observable<DashboardAccess>

// Soumission B2
submitB2Certificate(data: B2CertificateRequest): Observable<OnboardingStatus>

// Administration
getOnboardingStats(): Observable<OnboardingStats>
validateB2Certificate(userId: number, notes: string): Observable<any>
```

### StudentService
```typescript
// Profil étudiant
getStudentProfile(): Observable<StudentProfile>
updateStudentProfile(data: Partial<StudentProfile>): Observable<StudentProfile>

// Dashboard
getStudentDashboard(): Observable<StudentDashboard>

// Documents
uploadDocument(file: File, type: string): Observable<any>
getDocuments(): Observable<any[]>
```

## Configuration

### Environnement
```typescript
// src/environments/environment.ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api',
  appName: 'VisApp Famiglia',
  version: '1.0.0'
};
```

### Routes
```typescript
// Routes protégées
{ path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] }
{ path: 'onboarding', component: OnboardingComponent, canActivate: [AuthGuard] }
```

## Messages d'état

### États d'onboarding
- **ACCOUNT_CREATED**: "Compte créé - En attente du diplôme B2"
- **LANGUAGE_CERTIFICATE_PENDING**: "Diplôme B2 soumis - En cours de validation"
- **LANGUAGE_CERTIFICATE_VALIDATED**: "Diplôme B2 validé"
- **ONBOARDING_COMPLETED**: "Onboarding terminé - Accès complet"

### Messages de blocage
- **Pas de B2**: "Votre progression est enregistrée. Veuillez revenir lorsque vous aurez obtenu votre diplôme de langue B2 afin de continuer."
- **En attente**: "Votre diplôme B2 a été soumis et est en cours de validation par notre équipe."

## Démarrage

### Backend
```bash
cd vistafamiglia
./mvnw spring-boot:run
```

### Frontend
```bash
cd visap_famiglia_frond_end
npm install
ng serve
```

## Test du flux complet

1. **Inscription étudiant**
   - Aller sur `/register`
   - Sélectionner "ÉTUDIANT(E)"
   - Remplir le formulaire
   - Redirection vers `/onboarding`

2. **Soumission B2**
   - Sur `/onboarding`, remplir le formulaire B2
   - Soumettre le diplôme
   - Statut passe à "En attente"

3. **Validation admin** (via API)
   - `POST /api/student/onboarding/validate-b2-certificate/{userId}`
   - L'étudiant peut maintenant accéder au dashboard

4. **Accès dashboard**
   - Connexion sur `/login`
   - Redirection automatique vers `/dashboard`
   - Accès complet aux fonctionnalités

## Sécurité

- **JWT**: Tokens d'authentification sécurisés
- **Guards**: Protection des routes sensibles
- **Validation**: Côté client et serveur
- **CORS**: Configuré pour le développement local

## Gestion d'erreurs

- **Connexion**: Messages d'erreur spécifiques
- **Inscription**: Validation des champs
- **Onboarding**: Gestion des états de blocage
- **API**: Interception des erreurs HTTP

## Améliorations futures

- [ ] Upload de fichiers pour le diplôme B2
- [ ] Notifications en temps réel
- [ ] Interface d'administration
- [ ] Tests automatisés
- [ ] Documentation API Swagger
