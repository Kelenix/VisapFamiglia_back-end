# AUDIT COMPLET — VisApp Famiglia
**Date :** 13 mai 2026 | **Auditeur :** Claude Sonnet 4.6 (Senior Developer Review)
**Stack :** Spring Boot 3.x (Java 17) + Angular 18+ (Standalone Components)

---

## TABLE DES MATIÈRES

1. [Résumé Exécutif](#résumé-exécutif)
2. [Fonctionnalités Implémentées et Fonctionnelles](#fonctionnalités-implémentées-et-fonctionnelles)
3. [Fonctionnalités Implémentées avec Bugs](#fonctionnalités-implémentées-avec-bugs)
4. [Fonctionnalités Non Implémentées](#fonctionnalités-non-implémentées)
5. [Audit Backend — Module par Module](#audit-backend--module-par-module)
6. [Audit Frontend — Page par Page](#audit-frontend--page-par-page)
7. [Cohérence UI / Typographie / Couleurs](#cohérence-ui--typographie--couleurs)
8. [Problèmes de Sécurité Critiques](#problèmes-de-sécurité-critiques)
9. [Plan d'Action Priorisé](#plan-daction-priorisé)

---

## RÉSUMÉ EXÉCUTIF

L'application VisApp Famiglia est **partiellement fonctionnelle** mais présente des problèmes bloquants avant tout déploiement en production. Sur les ~12 modules backend et ~30 pages/composants frontend audités :

- **6 modules backend** ont des bugs critiques ou des fonctionnalités simulées
- **3 failles de sécurité majeures** dont 2 de niveau P0 (mot de passe en clair dans l'URL, endpoint admin ouvert à tous)
- **Le paiement est entièrement simulé** (aucun appel backend réel)
- **Les emails ne fonctionnent pas** (EmailService désactivé)
- **La logique d'inscription** envoie des valeurs hardcodées (date de naissance, pays) pour chaque étudiant

---

## FONCTIONNALITÉS IMPLÉMENTÉES ET FONCTIONNELLES

### BACKEND ✅
| Fonctionnalité | Module | Notes |
|---|---|---|
| Authentification JWT multi-rôles | `auth/` | Login standard + agent (code secret) |
| Inscription étudiant / parent / garant | `auth/` | Endpoints distincts opérationnels |
| Gestion des dossiers de visa (CRUD + workflow) | `dossier/` | Statuts DRAFT→SUBMITTED→IN_REVIEW→APPROVED/REJECTED |
| Upload et vérification de documents | `document/` | Multipart, hash SHA-256, types validés |
| Tableau de bord administrateur (statistiques) | `admin/` | Dossiers, utilisateurs, performances |
| Gestion agents (création, assignation dossiers) | `agent/`, `admin/` | Approve/review/reject fonctionnels |
| Gestion liens parent-enfant | `parent/` | Création + vérification par email |
| Système de notifications (in-app) | `notification/` | Lecture, marquage lu, filtrage par rôle |
| Messagerie interne (conversations + messages) | `messaging/` | CRUD complet, archivage, compteur non-lus |
| Données de référence (pays, institutions, niveaux) | `reference/` | Tous les endpoints opérationnels |
| Profil étudiant + onboarding B2 | `student/` | Soumission certificat B2, validation admin |
| Assignations garants | `guarent/` | Assignation, accept/reject par garant |
| Assignations premium (agent→étudiant) | `admin/`, `notification/` | CRUD + notifications |
| Documentation Swagger/OpenAPI | `configuration/` | Swagger UI accessible |
| Configuration sécurité Spring Security | `securite/` | JWT stateless, filtres, @PreAuthorize |

### FRONTEND ✅
| Fonctionnalité | Page | Notes |
|---|---|---|
| Page de connexion | `/login` | Toggle password, mode agent, returnUrl |
| Dashboard administrateur | `/admin` | Stats complètes, navigation |
| Validation certificat B2 (admin) | `/admin/validation/:id` | Approve/reject avec notes |
| Gestion assignations premium | `/admin/premium-assignments` | Modal complet, déduplication |
| Création de structures | `/admin/create-structure` | Upload image, mode édition |
| Dashboard dossiers étudiant | `/student/dossier` | CRUD, soumission, progression docs |
| Notifications étudiant | `/student/notifications` | Liste, marquage lu, types colorés |
| Messagerie liste conversations | `/messaging` | Recherche, archivage, compteur |
| Messagerie détail conversation | `/messaging/:id` | Envoi messages, scroll auto |
| Dashboard parent | `/parent/dashboard` | Stats enfants, dossiers, notifications |
| Assignations garant | `/guarantor/assignments` | Accept/reject, contact étudiant |
| Guards d'authentification | `/guards/` | AuthGuard + StudentGuard fonctionnels |
| Cohérence palette de couleurs | Global | `--primary-green`, `--accent-green` respectés |

---

## FONCTIONNALITÉS IMPLÉMENTÉES AVEC BUGS

### BACKEND ⚠️
| Fonctionnalité | Module | Problème |
|---|---|---|
| **Endpoint auto-assignation agent** | `agent/` | Lève toujours une RuntimeException — endpoint cassé intentionnellement |
| **Documents en attente (agent)** | `agent/` | `getDocumentsPending()` / `getDocumentsInReview()` retournent toujours des listes vides |
| **Contact agent (étudiant)** | `dossier/` | Crée une réponse fictive sans persistance (`REQ-` + timestamp) |
| **Vérification mineur** | `student/` | `isMinor()` retourne toujours `false` — logique non implémentée dans PolicyService |
| **Notifications email** | `notification/` | `EmailService` désactivé (sans `@Service`) — aucun email n'est envoyé |
| **Erreurs 500 au lieu de 404** | `GlobalExceptionHandler` | `NoSuchElementException` non gérée → 500 sur ressource inexistante |
| **Workflow dossiers incohérent** | `dossier/`, `agent/`, `admin/` | 3 implémentations différentes de approve/reject avec vérifications de statut inconsistantes |
| **Numérotation des dossiers** | `dossier/` | Race condition possible si 2 dossiers créés simultanément |
| **Chemins upload fichiers** | `document/` | Chemin relatif `uploads/` — cassé en production/Docker |
| **`@Transactional` sur méthodes privées** | `notification/` | Propagation `REQUIRES_NEW` sans effet sur méthodes privées Spring |
| **Suppression documents à l'approbation** | `dossier/` | Tous les documents sont supprimés lors d'approbation/rejet — l'étudiant perd ses docs |
| **Dossier sans propriétaire possible** | Entité `VisaDossier` | `@ManyToOne(optional=true)` — incohérence avec la contrainte métier |
| **Duplication approve/reject** | 3 modules | AdminService exige `IN_REVIEW`, DossierService n'exige rien, AgentService accepte `SUBMITTED` ou `IN_REVIEW` |

### FRONTEND ⚠️
| Fonctionnalité | Page | Problème |
|---|---|---|
| **Inscription étudiant** | `/verify-info` | Envoie `birthDate: '1990-01-01'`, `birthCountry: 'Cameroon'`, `visaCountry: 'Italy'` hardcodés pour TOUS |
| **Paiement** | `/student/payment` | Aucun appel backend — dialogue de succès simulé, aucun enregistrement |
| **Redirection post-login parent/garant** | `/login` | Redirigé vers `/` (home) au lieu du dashboard |
| **Race condition login** | `/login` | Vérification du rôle avant la fin du chargement `currentUser` |
| **Onboarding** | `/onboarding` | Page de confirmation affichée avant la réponse serveur |
| **Contact agent** | `/student/contact-agent` | `dossierId` récupéré mais jamais utilisé — pas d'appel API |
| **Détails dossier admin** | `/admin/dossier/:id` | Charge TOUS les dossiers pour en trouver un par ID |
| **Double setInterval** | dashboard étudiant + agent | 2 intervalles créés dans `ngOnInit()`, fuites mémoire (non nettoyés dans `ngOnDestroy`) |
| **Profil étudiant** | `/student/profile` | `hasChanges()` retourne toujours `true` — bouton sauvegarde toujours actif |
| **Lier un enfant (parent)** | `/parent/children/link` | `relationship` et `message` collectés mais non envoyés au backend |
| **Navigation enfants (parent)** | `/parent/children` | Routes `/parent/children/:id` et `/parent/children/:id/dossiers` inexistantes |
| **Nouvelle conversation** | `/messaging/new` | `queryParam studentId` ignoré — pas de pré-remplissage destinataire |
| **Interface DossierResponse** | Services | Champ `status` (dossier.service) vs `dossierStatus` (agent.service) — incompatibles |
| **AgentGuard** | `/guards/agent.guard` | `hasRole('ROLE_AGENT')` vs `isAgent()` qui accepte `'AGENT'` sans préfixe — incohérence |
| **AdminGuard** | `/guards/admin.guard` | Redirige vers `/dashboard` qui n'existe pas dans les routes |
| **URL images structures** | `/admin/create-structure` | `window.location.host` au lieu de `environment.apiUrl` — cassé en production |
| **`AdminService.isAdmin()`** | `admin.service.ts` | Retourne toujours `true` — vérification sans effet |
| **Dashboard garant** | `/guarantor/dashboard` | Utilise `AdminService.getMyAssignedStudents()` — couplage incorrect |
| **Profil garant** | `/guarantor/profile` | Appelle `PATCH /guarant-assignments/profile` — endpoint sémantiquement incorrect |
| **Intercepteur JWT absent** | `app.config.ts` | Headers auth ajoutés manuellement dans 50+ appels HTTP — duplication massive |
| **Lazy loading absent** | `app.routes.ts` | Tout chargé eagerly — impact performance au démarrage |

---

## FONCTIONNALITÉS NON IMPLÉMENTÉES

### Selon le fichier "Fonctionnalités à implémenter.md" et README

| Fonctionnalité | Priorité | Statut Backend | Statut Frontend |
|---|---|---|---|
| **Forum communautaire** (posts, commentaires, modération) | Basse | ❌ Absent | ❌ Absent |
| **Vérification d'email à l'inscription** | Haute | ❌ Absent | ❌ Absent |
| **Réinitialisation de mot de passe** | Haute | ❌ Absent | ❌ Absent (`href="#"`) |
| **Notifications email** | Haute | ❌ Service désactivé | ❌ N/A |
| **Notifications SMS** | Basse | ❌ Absent | ❌ Absent |
| **WebSocket / notifications temps réel** | Moyenne | ❌ Absent | ❌ Absent (polling uniquement) |
| **Paiement réel (Stripe/Orange Money)** | Haute | ❌ Absent | ⚠️ Interface présente mais simulée |
| **Certificats de langue (CRUD complet)** | Moyenne | ⚠️ Partiel (onboarding B2 uniquement) | ⚠️ Partiel |
| **Gestion des préférences utilisateur** | Basse | ❌ Absent | ❌ Absent |
| **Modification du mot de passe (profil)** | Haute | ❌ Absent | ❌ Absent |
| **Pagination sur les listes** | Moyenne | ❌ Absent (toutes listes chargées) | ❌ Absent |
| **Recherche/filtre utilisateurs (admin)** | Moyenne | ❌ Absent | ⚠️ Filtre côté client uniquement |
| **Audit logs / RGPD / droit à l'oubli** | Moyenne | ❌ Absent | ❌ Absent |
| **Demandes d'admission universitaires** | Basse | ❌ Absent | ⚠️ Page statique présente |
| **Refresh token JWT** | Haute | ❌ Absent (token unique) | ❌ Absent |
| **Statistiques avancées performance** | Basse | ⚠️ Partiel | ⚠️ Partiel |
| **Gestion des erreurs globale (frontend)** | Haute | N/A | ❌ Pas d'ErrorHandler global |
| **Page 404 personnalisée** | Basse | N/A | ❌ Wildcard → home sans message |
| **Tests unitaires** | Haute | ❌ Aucun test existant | ❌ Aucun test existant |
| **Rate limiting (anti-bruteforce)** | Haute | ❌ Absent | N/A |
| **Profil garant (endpoints dédiés)** | Moyenne | ⚠️ Mutualisé avec guarant-assignments | ⚠️ Mal routé |

---

## AUDIT BACKEND — MODULE PAR MODULE

### [AUTH] — ⚠️ Partiel

**Endpoints présents :**
```
POST /api/auth/register               ← FAILLE : accessible à ROLE_ADMIN sans auth
POST /api/auth/register/student
POST /api/auth/register/parent
POST /api/auth/register/guarantor
POST /api/auth/login
POST /api/auth/login/agent
GET  /api/auth/check-agent-email
GET  /api/auth/info-profile
```

**Bugs :**
- `POST /api/auth/register` n'est pas protégé et accepte `ROLE_ADMIN` — **n'importe qui peut se créer un compte admin**
- Le `secretCode` de l'agent est stocké et comparé **en clair** (non haché) — compromis en cas de fuite DB
- Aucune annotation `@Valid` sur les DTOs d'inscription — validations uniquement en contrôleur
- NPE possible si `secretCode` est null en base lors du login agent
- **Réinitialisation de mot de passe absente**
- **Vérification d'email absente**
- **Refresh token absent** (expiration sans renouvellement)

---

### [SECURITE] — ⚠️ Partiel

**Bugs critiques :**
- `/api/student/**` (sans `s`) déclaré `permitAll()` — **toutes les pages onboarding/dashboard student sont publiques sans authentification**
- CORS `setAllowedOriginPatterns("*")` avec `setAllowCredentials(true)` — trop permissif
- `@PreAuthorize("hasAnyRole('ADMIN','AGENT')")` sans préfixe `ROLE_` dans modules `parent/`, `guarent/`, `admin/` — comportement imprévisible selon la version Spring Security
- `isAccountNonLocked()` et `isEnabled()` retournent `true` sauf pour les garants — désactivation d'un étudiant/agent non supportée
- `PolicyService.isMinor()` retourne toujours `false` — logique mineurs non fonctionnelle

---

### [ADMIN] — ⚠️ Partiel

**Endpoints présents :** 22 endpoints couvrant statistiques, CRUD agents/parents/garants, gestion dossiers, assignations premium, messagerie

**Bugs :**
- Dizaines de `System.out.println("=== DEBUG: ...")` à nettoyer pour la production
- Cast non sécurisé `(Map<String, Long>)` dans `getDossierStatistics()`
- Déduplication manuelle des `PremiumAssignment` (symptôme d'un problème de requête JPQL avec produit cartésien)
- Logique métier complexe directement dans le contrôleur (`assignStudentToGuarantor`)
- **Pas de pagination** sur les listes — risque de surcharge mémoire avec beaucoup de données
- Pas d'endpoint pour modifier un garant

---

### [AGENT] — ⚠️ Partiel

**Endpoints présents :** Dashboard, listes dossiers (tous statuts), approve/review/reject, détail dossier

**Bugs :**
- `POST /api/agent/dossiers/{id}/assign` lève **systématiquement** une `RuntimeException` — endpoint annoncé mais non fonctionnel
- `GET /api/agent/documents/pending` et `/in-review` retournent **toujours des listes vides**
- `Hibernate.initialize()` appelé manuellement — contournement d'un problème de LAZY loading non résolu
- Incohérence workflow : `reviewDossier()` n'accepte que `SUBMITTED`, `approveDossier()` accepte `SUBMITTED` ou `IN_REVIEW`

---

### [DOSSIER] — ⚠️ Partiel

**Endpoints présents :** CRUD complet, submit, approve, reject, review, renew, progress, missing-documents, contact-agent

**Bugs :**
- `orElseThrow()` sans message → `NoSuchElementException` non gérée → **HTTP 500 au lieu de 404**
- `contact-agent` ne persiste rien — simulation avec ID fictif `"REQ-" + timestamp`
- Race condition sur la numérotation des dossiers (pas de séquence DB ou verrou)
- Documents supprimés à l'approbation/rejet — l'étudiant **perd ses documents**
- Triple implémentation approve/reject incohérente entre `DossierService`, `AdminService`, `AgentService`

---

### [DOCUMENT] — ⚠️ Partiel (réserves importantes)

**Endpoints présents :** Upload, vérification, download, liste, update, delete

**Bugs :**
- Chemin upload relatif `Path.of("uploads")` — **cassé en production et Docker**
- Limite 1 MB hardcodée sans correspondance avec `spring.servlet.multipart.max-file-size`
- `DocumentService.repository()` expose le repository brut — violation d'encapsulation
- Pas de vérification que l'utilisateur est propriétaire du dossier avant upload
- `IOException` propagée non wrappée dans le contrôleur — 500 non contrôlé sur suppression

---

### [STUDENT] — ⚠️ Partiel

**Endpoints présents :** Profil CRUD, mineur-status, welcome, dashboard, messaging-status, messaging-activate, onboarding (status, initialize, submit-b2, validate-b2)

**Bugs :**
- `/api/student/**` entièrement public (cf. section sécurité)
- `StudentOnboardingController` reconstruit manuellement le JWT au lieu d'utiliser `@AuthenticationPrincipal` — code fragile dupliqué
- Endpoint debug `GET /admin/debug/user` expose un extrait du hash de mot de passe — **à supprimer**
- `checkMinorStatus()` retourne toujours `isMinor: false` (PolicyService non implémenté)
- `B2CertificateRequestDto` dans le package `controller` au lieu de `dto`

---

### [NOTIFICATION] — ⚠️ Partiel

**Endpoints présents :** Liste, non-lus, compteur non-lus, mark-read, mark-all-read, assignments agent, assignment étudiant

**Bugs :**
- `EmailService` sans annotation `@Service` — **aucun email n'est jamais envoyé**
- `@Transactional(propagation = REQUIRES_NEW)` sur méthodes privées — **ignoré par Spring** (proxy ne peut pas intercepter les méthodes privées)
- Notifications créées directement via `notificationRepository.save()` dans `AdminService` au lieu d'utiliser `NotificationService` — incohérence

---

### [MESSAGING] — ✅ OK (avec réserves)

**Endpoints présents :** CRUD conversations, messages, read, archive, compteur non-lus

**Réserves :**
- Route `/conversations/unread/count` vs `/conversations/{id}` — risque d'ambiguïté
- Code d'activation de messagerie renvoyé en clair dans `getMessagingStatus()` (visible par l'étudiant)
- `ROLE_PARENT` exclu de la messagerie — incohérence avec la logique de liaison parent-enfant

---

### [PARENT] — ⚠️ Partiel

**Endpoints présents :** Création liens (directe + par email), liste liens, vérification, profil CRUD

**Bugs :**
- `hasAnyRole('ADMIN','AGENT')` sans préfixe `ROLE_` — comportement incertain
- `updateParentProfile()` modifie `User` directement depuis le contrôleur
- NPE potentiel dans `toEnrichedDto()` sur `link.getChild()` / `link.getParent()`

---

### [GUARENT] — ⚠️ Partiel

**Endpoints présents :** Assignation, changement statut, mes-étudiants, mon-garant, liste garants, profil CRUD

**Bugs :**
- `update()` (changement statut) ne vérifie pas que le garant est bien l'assignataire — **n'importe quel garant peut modifier le statut d'une assignation qui ne lui appartient pas**
- Faute d'orthographe systématique dans tout le package : `guarent` au lieu de `guarant`
- `@PreAuthorize` sans préfixe `ROLE_` sur plusieurs endpoints
- Pas de `@RequestMapping` au niveau de la classe du contrôleur

---

### [REFERENCE] — ✅ OK

Tous les endpoints opérationnels. Module bien implémenté.

---

### [CONFIGURATION / GLOBAL] — ⚠️ Partiel

**GlobalExceptionHandler :**
- `IllegalArgumentException` mappe vers HTTP 404 alors qu'elle est levée pour validation de fichier (devrait être 400)
- `NoSuchElementException` non gérée → HTTP 500

**ConfigurationDataBase :** À vérifier qu'aucun `data.sql` ou `schema-drop` ne réinitialise la base au démarrage.

---

## AUDIT FRONTEND — PAGE PAR PAGE

### AUTH

#### [/login] — ⚠️ Partiel
- **Bug P1 :** Parent et Garant redirigés vers `/` (home) après login — pas de dashboard
- **Bug P1 :** Race condition entre la réponse de login et la vérification du rôle
- **Bug P2 :** `checkStudentOnboardingStatus()` appelle `this.http.get()` sans auth headers
- **Manquant :** Page "Mot de passe oublié" (lien `href="#"` mort)

#### [/register] — ❌ Problème critique
- **Bug P0 :** Mot de passe transmis en **clair dans les query params** (`?password=xxx&confirmPassword=xxx`) — visible dans l'URL du navigateur, historique, logs
- **Bug P1 :** Champ `phone` collecté mais non inclus dans `StudentRegisterRequest` — perdu
- **Manquant :** Validation force mot de passe, format téléphone

#### [/conditions] — ❌ Problème (hérite du bug P0)
- Continue de transporter `password`/`confirmPassword` en query params

#### [/verify-info] — ❌ Problème critique
- **Bug P0 :** Reçoit le mot de passe depuis les query params (en clair dans l'URL)
- **Bug P0 :** Valeurs **hardcodées pour tous les étudiants** : `birthDate: '1990-01-01'`, `birthCountry: 'Cameroon'`, `visaDepositCountry: 'Italy'`, `currentStudyLevel: 'Bachelor'`
- **Bug P1 :** `fullName.split(' ', 2)` brise les prénoms composés (ex: "Jean Marie Dupont" → `lastName = undefined`)
- **Bug P1 :** `registerParent()` envoie `studentEmail: ''` vide
- **Bug P1 :** `registerGuarantor()` envoie `organization`, `position`, `experience` vides
- **Bug P2 :** `cancelSubmission()` redirige vers `/dashboard` qui n'existe pas

---

### ONBOARDING

#### [/onboarding] — ⚠️ Partiel
- **Bug P1 :** Page de confirmation affichée avant la réponse du serveur
- **Bug P2 :** `uploadProgress` simulé côté client, non lié à la progression HTTP réelle
- **Bug P2 :** Redirections vers `/dashboard` (inexistant) au lieu de `/student/dashboard`
- **Manquant :** Validation type/taille fichier côté frontend

---

### ESPACE ÉTUDIANT

#### [/student/dashboard] — ⚠️ Partiel
- **Bug P2 :** Double `setInterval` dans `ngOnInit()` créant deux boucles distinctes
- **Bug P2 :** Compteur de requêtes parallèles manuel fragile — `isLoading` peut rester bloqué
- **Manquant :** Le bandeau d'activation de messagerie ne s'affiche jamais (`showOnboardingStatus = false` par défaut)

#### [/student/dossier] — ✅ OK (le mieux implémenté)
- `setInterval` auto-reload présent — mais non nettoyé dans `ngOnDestroy()` → fuite mémoire
- Champ `status` vs `dossierStatus` selon le service utilisé (cf. anomalies services)

#### [/student/documents/:dossierId] — ⚠️ Partiel
- **Bug P2 :** Liste des types requis incohérente entre `documents.ts` (14 types) et `dossier.ts` (12 types)
- `PASSPORT` présent dans `documents.ts`, absent de `dossier.ts`

#### [/student/contact-agent/:dossierId] — ⚠️ Partiel
- **Bug P2 :** `dossierId` récupéré dans `ngOnInit()` mais jamais utilisé
- Affiche des packs premium via `PremiumServicesComponent` mais aucun appel API
- **Manquant :** Logique de sélection de pack + envoi de demande

#### [/student/payment/:packId/:dossierId] — ❌ Problème critique
- **Bug P0 :** `proceedToPayment()` ne fait aucun appel API — dialogue de succès simulé
- Données des packs hardcodées dans le composant, `PremiumService` (avec Stripe) non utilisé
- IDs packs incohérents : `'premium-basic'` (composant) vs `'premium-base'` (PremiumService)
- Orange Money et IBAN marqués "disponibles" sans aucune logique de traitement

#### [/student/notifications] — ⚠️ Partiel
- **Bug P3 :** Message de succès "Notifications chargées" affiché à chaque chargement (intrusif)
- `contactAgent()` affiche `this.success = ...` sans naviguer ni ouvrir de messagerie

#### [/student/profile] — ⚠️ Partiel
- **Bug P2 :** `hasChanges()` retourne toujours `true` — bouton "Sauvegarder" toujours actif
- `deleteProfile()` sans confirmation de mot de passe
- Erreurs partielles lors du chargement des données de référence mal gérées

---

### ESPACE ADMIN

#### [/admin] — ✅ OK
- Bug mineur : bouton "Ajouter un étudiant" sans `routerLink` ni `(click)` — bouton mort

#### [/admin/students] — ⚠️ Partiel
- `adminService.isAdmin()` retourne toujours `true` — vérification sans effet

#### [/admin/dossiers] — ⚠️ Partiel
- `loadStats()` fait un second appel HTTP identique à `loadDossiers()` — doublon inutile

#### [/admin/dossiers/:id] — ❌ Problème
- **Bug P2 :** Charge **tous les dossiers** puis filtre localement par ID — très inefficace et fragile en pagination

#### [/admin/validation/:id] — ✅ OK (bien implémenté)

#### [/admin/premium-assignments] — ✅ OK (bien implémenté)

#### [/admin/create-structure] — ✅ OK avec bug mineur
- **Bug P3 :** URL image construite avec `window.location.host` au lieu de `environment.apiUrl` — cassée en production

#### [/admin/agents, /admin/admins, /admin/parents, /admin/guarantors, /admin/structures, /admin/parent-links] — ⚠️ Partiel
Présents et fonctionnels selon le pattern général. Pas de pagination.

---

### ESPACE AGENT

#### [/agent] — ⚠️ Partiel
- **Bug P1 :** Double `setInterval` non stocké + `window.addEventListener('error')` non retiré dans `ngOnDestroy()` → **fuites mémoire**
- **Bug P1 :** `DialogService.showDossierApprovalConfirm()` / `showDossierReviewConfirm()` / `showDossierRemovalConfirm()` — existence de ces méthodes non confirmée → risque de `TypeError` runtime

#### [/agent/dossier/:id] — ⚠️ Partiel
- **Bug P3 :** `rejectDossier()` utilise `window.prompt()` — incohérent avec l'UX de l'application (devrait être un modal custom)

---

### ESPACE PARENT

#### [/parent/dashboard] — ✅ OK
- Templates inline dans `.ts` (pas de `.html` séparé) — déconseillé pour maintenabilité

#### [/parent/children] — ⚠️ Partiel
- **Bug P2 :** `viewChildDetails()` navigue vers `/parent/children/:id` — **route inexistante**
- **Bug P2 :** `viewChildDossiers()` navigue vers `/parent/children/:id/dossiers` — **route inexistante**

#### [/parent/children/link] — ⚠️ Partiel
- **Bug P2 :** Champs `relationship` et `message` collectés dans le formulaire mais **non envoyés** au backend (`createParentLinkByEmail()` n'envoie que `childEmail`)

---

### ESPACE GARANT

#### [/guarantor/dashboard] — ⚠️ Partiel
- **Bug P3 :** Utilise `AdminService.getMyAssignedStudents()` — couplage incorrect avec AdminService

#### [/guarantor/assignments] — ✅ OK

#### [/guarantor/profile] — ⚠️ Partiel
- `updateProfile()` et `deleteProfile()` appellent des endpoints `guarant-assignments/profile` — sémantiquement incorrects

---

### MESSAGERIE

#### [/messaging] — ✅ OK
#### [/messaging/:id] — ✅ OK
- **Manquant :** Pas de polling/WebSocket — nouveaux messages visibles seulement après rechargement

#### [/messaging/new] — ⚠️ Partiel
- **Bug P3 :** `queryParam studentId` passé depuis GuarantorDashboard jamais lu — pas de pré-remplissage destinataire

---

### PAGES LÉGALES / STATIQUES

#### [/features, /contact, /university-admission, /legal/*] — ⚠️ Statiques
Pages présentes mais sans interaction backend réelle. `/university-admission` est une page statique informative.

---

## COHÉRENCE UI / TYPOGRAPHIE / COULEURS

### Variables CSS globales définies dans `styles.css`
```css
--primary-green:    #1A472A   /* couleur principale navigation/header */
--secondary-green:  #2D5A3D   /* hover states */
--accent-green:     #28a745   /* boutons primaires, badges actifs */
--primary-red:      #dc3545   /* boutons danger, alertes erreur */
--accent-red:       #8B4513   /* couleur secondaire rouge */
--gold:             #FFD700   /* badges premium */
--orange:           #FFA500   /* notifications, alertes secondaires */
```

### Points positifs ✅
- La palette `#1A472A / #28a745 / #dc3545` est respectée dans la quasi-totalité des composants
- Font-family `Inter` définie globalement, jamais redéfinie localement
- Boutons `.btn-primary` et `.btn-danger` cohérents sur toutes les pages
- Icônes FontAwesome utilisées uniformément

### Incohérences détectées ⚠️
| Problème | Fichier(s) | Description |
|---|---|---|
| Emojis dans les titres | `admin-dashboard.html` | Utilise `📋 👥 📊` alors que tout le reste utilise `<i class="fas ...">` |
| Templates inline | parent/guarantor `.ts` | 6 composants sans fichier `.html` séparé — cassent le pattern du projet |
| `btn-primary` sur 2 actions différentes | `admin-dashboard.html` | Deux actions sur la même carte visuellement identiques (sans distinction) |
| Couleur hardcodée | Quelques `.css` admin | `color: #1A472A` direct au lieu de `var(--primary-green)` |
| Manque `provideAnimations()` | `app.config.ts` | Les transitions CSS (modals, dropdown) peuvent dysfonctionner sans le provider Angular |

---

## PROBLÈMES DE SÉCURITÉ CRITIQUES

### 🔴 CRITIQUE (P0) — À corriger avant tout déploiement

1. **Mot de passe en clair dans l'URL** (`register.ts`, `conditions.ts`, `verify-info.ts`)
   - Les mots de passe sont passés en `queryParams` : visibles dans l'URL, l'historique du navigateur, les logs serveur et les referrer HTTP.
   - **Correction :** Utiliser le `Router state` (`{ state: formData }`) ou `sessionStorage` temporaire avec nettoyage immédiat.

2. **`POST /api/auth/register` non protégé acceptant `ROLE_ADMIN`** (backend `AuthController`)
   - N'importe quel utilisateur anonyme peut se créer un compte administrateur.
   - **Correction :** Retirer `ROLE_ADMIN` des rôles autorisés à l'auto-inscription, ou protéger l'endpoint avec `@PreAuthorize`.

3. **Paiement entièrement simulé** (`payment.component.ts`)
   - Le bouton de paiement affiche un dialogue de succès sans aucune transaction réelle.
   - **Correction :** Intégrer un vrai système de paiement (Stripe, CinetPay, etc.) ou désactiver le bouton avec un message "Bientôt disponible".

### 🟠 IMPORTANT (P1)

4. **`/api/student/**` entièrement public** (backend `ConfigurationSecurite`)
   - Toutes les routes d'onboarding et dashboard étudiant sont accessibles sans authentification.
   - **Correction :** Renommer le mapping ou protéger `/api/student/**` avec `authenticated()`.

5. **Code secret agent non haché** (backend `AuthController`)
   - Stocké et comparé en clair — compromis en cas de fuite DB.
   - **Correction :** Hacher le code avec BCrypt à la création, comparer avec `passwordEncoder.matches()`.

6. **Endpoint debug exposant des données de sécurité** (backend `StudentOnboardingController`)
   - `GET /admin/debug/user` expose un extrait du hash de mot de passe.
   - **Correction :** Supprimer cet endpoint.

7. **Données hardcodées dans l'inscription étudiant** (frontend `verify-info.ts`)
   - Tous les étudiants se créent avec `birthDate: '1990-01-01'` et `birthCountry: 'Cameroon'`.
   - **Correction :** Ajouter ces champs au formulaire d'inscription ou à l'onboarding.

---

## PLAN D'ACTION PRIORISÉ

### Phase 1 — SÉCURITÉ (Bloquant pour production)

- [ ] **Corriger la transmission du mot de passe** dans le flow inscription (P0)
- [ ] **Protéger `POST /api/auth/register`** contre la création de comptes ROLE_ADMIN (P0)
- [ ] **Désactiver ou remplacer le paiement simulé** par un vrai système ou une page "Bientôt disponible" (P0)
- [ ] **Protéger `/api/student/**`** dans `ConfigurationSecurite` (P1)
- [ ] **Hacher le code secret agent** avec BCrypt (P1)
- [ ] **Supprimer l'endpoint debug** `/admin/debug/user` (P1)
- [ ] **Ajouter les vrais champs** dans le formulaire d'inscription étudiant (`birthDate`, `birthCountry`, etc.) (P0)

### Phase 2 — BUGS FONCTIONNELS (Bloquant pour une utilisation correcte)

- [ ] **Corriger la redirection post-login** pour les rôles PARENT et GARANT (P1)
- [ ] **Corriger `GlobalExceptionHandler`** pour `NoSuchElementException` → 404 (P1)
- [ ] **Ajouter un intercepteur JWT** centralisé dans `app.config.ts` (P2)
- [ ] **Ajouter `GET /admin/dossiers/{id}`** dans AdminService et backend (P2)
- [ ] **Corriger les routes inexistantes** dans les gardes (`/dashboard` → `/admin`) et parent (`/parent/children/:id`) (P2)
- [ ] **Nettoyer les `setInterval` dans `ngOnDestroy()`** pour éviter les fuites mémoire (P2)
- [ ] **Unifier l'interface `DossierResponse`** (`status` vs `dossierStatus`) (P2)
- [ ] **Activer `EmailService`** et implémenter les envois d'email (P2)
- [ ] **Corriger le chemin d'upload** vers une valeur configurable via `@Value` (P2)
- [ ] **Corriger `registerParent()`** et `registerGuarantor()` pour envoyer les champs manquants (P2)

### Phase 3 — AMÉLIORATIONS ET FONCTIONNALITÉS MANQUANTES

- [ ] Implémenter la vérification d'email à l'inscription
- [ ] Implémenter la réinitialisation de mot de passe
- [ ] Implémenter `PolicyService.isMinor()` correctement
- [ ] Implémenter la pagination sur toutes les listes
- [ ] Ajouter le refresh token JWT
- [ ] Implémenter WebSocket pour les notifications temps réel
- [ ] Compléter le flow "Contact Agent" côté étudiant
- [ ] Ajouter les templates `.html` séparés pour composants parent/garant
- [ ] Corriger la cohérence des types de documents entre pages étudiant
- [ ] Préserver les documents lors du rejet/approbation d'un dossier
- [ ] Ajouter `provideAnimations()` dans `app.config.ts`
- [ ] Implémenter lazy loading des routes Angular
- [ ] Ajouter une page 404 personnalisée
- [ ] Supprimer tous les `System.out.println()` de debug du backend
- [ ] Unifier la logique approve/reject en un seul point (DossierService)
- [ ] Ajouter rate limiting (anti-bruteforce sur `/api/auth/login`)
- [ ] Configurer CORS pour les domaines production uniquement
- [ ] Implémenter les logs d'audit RGPD

---

*Rapport généré le 13 mai 2026 — VisApp Famiglia v1.0*
