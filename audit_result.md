# AUDIT — VisApp Famiglia — RESTE À FAIRE
**Mise à jour :** 27 mai 2026
**Stack :** Spring Boot 3.5 (Java 17) + Angular 20 (Standalone Components)

> Ce fichier ne liste que les fonctionnalités **à améliorer** ou **non encore implémentées**.
> Les items déjà corrigés (P0 mot de passe en URL, sécurité register, BCrypt agent,
> EmailService, intercepteur, lazy loading, 404, reset password, SSE, rate limiting,
> CORS configurable, PolicyService.isMinor, `setInterval` nettoyés, etc.) ont été
> retirés du document.

---

## TABLE DES MATIÈRES

1. [Bugs Backend restants](#bugs-backend-restants)
2. [Bugs Frontend restants](#bugs-frontend-restants)
3. [Fonctionnalités non implémentées](#fonctionnalités-non-implémentées)
4. [Incohérences UI / Code](#incohérences-ui--code)
5. [Plan d'action priorisé](#plan-daction-priorisé)

---

## BUGS BACKEND RESTANTS

| Priorité | Fonctionnalité | Module | Problème | Correction attendue |
|---|---|---|---|---|
| P1 | **Endpoint auto-assignation agent** | `agent/` | `POST /api/v1/agent/dossiers/{id}/assign` lève systématiquement une `RuntimeException` (AgentService L.186) | Soit retirer l'endpoint (et le supprimer du front), soit implémenter la vraie logique d'assignation |
| P1 | **Documents agent en attente / révision** | `agent/` | `getDocumentsPending()` et `getDocumentsInReview()` retournent toujours `List.of()` (AgentController L.127-138) | Implémenter la requête : documents des dossiers assignés à l'agent dont `verificationStatus = PENDING / IN_REVIEW` |
| P1 | **Contact agent (étudiant)** | `dossier/` | Ne persiste rien — retourne un `REQ-` + timestamp fictif (DossierController L.381) | Créer une entité `AgentContactRequest`, persister la demande, notifier l'agent |
| P1 | **Suppression documents à l'approbation** | `dossier/` | Tous les documents sont supprimés lors d'approbation/rejet — l'étudiant **perd ses preuves** | Conserver les documents (statut `ARCHIVED`) après décision finale |
| P2 | **Triple implémentation approve/reject** | `dossier/`, `agent/`, `admin/` | `AdminService` exige `IN_REVIEW`, `DossierService` n'exige rien, `AgentService` accepte `SUBMITTED` ou `IN_REVIEW` — comportements divergents | Centraliser dans `DossierService.approve(id, actor)` + `reject(id, actor, reason)` ; les autres services délèguent |
| P2 | **Numérotation des dossiers** | `dossier/` | Race condition possible (pas de séquence DB ni verrou) | Utiliser une séquence PostgreSQL ou `SELECT ... FOR UPDATE` |
| P2 | **Dossier sans propriétaire possible** | Entité `VisaDossier` | `@ManyToOne(optional=true)` — un dossier peut exister sans owner | Passer à `optional=false` + migration des données |
| P2 | **`@PreAuthorize` sans préfixe `ROLE_`** | `guarent/`, `parent/`, `admin/` | `hasAnyRole('AGENT','ADMIN')` au lieu de `hasAnyRole('ROLE_AGENT','ROLE_ADMIN')` (GuarantAssignmentController L.111, 192) | Uniformiser sur les conventions Spring Security |
| P2 | **`guarent` vs `guarant`** | Tout le package `guarent/` | Faute d'orthographe systématique dans nom de package, classes, endpoints | Renommer en `guarant` (refactor large) |
| P2 | **Garant peut modifier l'assignation d'un autre** | `guarent/` | `update()` ne vérifie pas que le garant est bien l'assignataire | Ajouter contrôle `assignment.getGuarant().equals(principal)` |
| P2 | **`DocumentService.repository()` exposé** | `document/` | Le repository brut est public — violation d'encapsulation | Supprimer la méthode, exposer des méthodes métier |
| P2 | **Pas de vérification propriétaire avant upload** | `document/` | Un étudiant pourrait uploader sur le dossier d'un autre | Ajouter contrôle `dossier.getOwner().equals(principal)` |
| P2 | **Cast non sécurisé** | `admin/` | `(Map<String, Long>)` dans `getDossierStatistics()` | Utiliser un DTO typé |
| P2 | **Logique métier dans le contrôleur** | `admin/` | `assignStudentToGuarantor` directement dans le contrôleur | Déplacer dans `AdminService` |
| P3 | **Code d'activation messagerie en clair** | `messaging/` | `getMessagingStatus()` renvoie le code visible côté étudiant | Ne pas renvoyer ce champ au front |
| P3 | **`ROLE_PARENT` exclu de la messagerie** | `messaging/` | Incohérent avec la logique de liaison parent-enfant | Autoriser parent ↔ agent dans le scope |
| P3 | **`StudentOnboardingController` reconstruit le JWT manuellement** | `student/` | Au lieu d'utiliser `@AuthenticationPrincipal` | Refactor pour utiliser l'annotation |
| P3 | **`B2CertificateRequestDto` mal placé** | `student/` | Dans le package `controller` au lieu de `dto` | Déplacer dans `student.dto` |
| P3 | **Pas d'endpoint pour modifier un garant** | `admin/` | Lecture seule en admin | Créer `PATCH /admin/guarants/{id}` |
| P3 | **NPE potentiel `toEnrichedDto()`** | `parent/` | `link.getChild()` / `link.getParent()` peuvent être null | Null-checks ou `Optional` |
| P3 | **`updateParentProfile()` modifie `User` depuis le contrôleur** | `parent/` | Couplage incorrect | Déplacer dans le service |
| P3 | **`IOException` non wrappée** | `document/` | Propagée dans le contrôleur → 500 brut sur suppression | Wrapper en `RuntimeException` métier ou gérer dans `GlobalExceptionHandler` |
| P3 | **Limite 1 MB document hardcodée** | `document/` | Sans correspondance avec `spring.servlet.multipart.max-file-size: 10MB` | Aligner via `@Value` |
| P3 | **Déduplication manuelle PremiumAssignment** | `admin/` | Symptôme d'un produit cartésien JPQL | Corriger la requête (DISTINCT ou JOIN FETCH) |
| P3 | **Aucune annotation `@Valid` sur DTOs d'inscription** | `auth/` | Validation uniquement dans le contrôleur | Ajouter `@Valid` + Bean Validation sur DTOs |
| P3 | **NPE possible `secretCode` null** | `auth/` | Si DB en mauvais état | Null-check explicite |

---

## BUGS FRONTEND RESTANTS

| Priorité | Fonctionnalité | Page | Problème | Correction attendue |
|---|---|---|---|---|
| P1 | **Onboarding** | `/onboarding` | Page de confirmation parfois affichée avant la réponse serveur ; `uploadProgress` simulé non lié à la progression HTTP réelle | Attendre la réponse 2xx avant confirmation ; utiliser `HttpEvent.UploadProgress` |
| P1 | **Contact agent étudiant** | `/student/contact-agent/:dossierId` | `dossierId` récupéré dans `ngOnInit()` mais jamais utilisé — pas d'appel API | Implémenter la sélection de pack + l'envoi de la demande au backend |
| P2 | **Lier un enfant (parent)** | `/parent/children/link` | `relationship` et `message` collectés mais non envoyés (`createParentLinkByEmail()` n'envoie que `childEmail`, link-child.ts L.188) | Étendre `createParentLinkByEmail` pour transmettre les 3 champs ; ajouter le DTO côté backend |
| P2 | **`AdminService.isAdmin()` toujours `true`** | `admin.service.ts` L.236-239 | Retourne aveuglément `true` | Lire le rôle depuis `AuthService` |
| P2 | **URL images structures cassée en prod** | `/admin/create-structure` L.124 | `window.location.protocol/host` au lieu de `environment.apiUrl` | Remplacer par `${environment.apiUrl}/admin/institution-types/images/${filename}` |
| P2 | **Dashboard / Profil garant mal couplés** | `/guarantor/dashboard`, `/guarantor/profile` | Utilise `AdminService.getMyAssignedStudents()` ; profil appelle `PATCH /guarant-assignments/profile` | Créer un `GuarantorService` dédié + endpoints `/api/v1/guarant/profile` sémantiques |
| P2 | **Détails dossier admin — chargement documents** | `/admin/dossiers/:id` | Chargement des documents en deux appels séparés (dossier + documents) | Inclure les documents dans la réponse `getDossierById` |
| P2 | **`fullName.split(' ', 2)` casse les prénoms composés** | `/verify-info` | "Jean Marie Dupont" → `lastName = undefined` | Le formulaire collecte déjà `firstName`/`lastName` séparément — supprimer le split résiduel |
| P2 | **`registerParent()` / `registerGuarantor()`** | `/verify-info` | `organization`, `position`, `experience` collectés mais les champs ne sont pas exigés côté backend | Soit ajouter au DTO backend, soit cacher les champs côté front |
| P3 | **`/student/dashboard` — `isLoading` peut rester bloqué** | `/student/dashboard` | Compteur de requêtes parallèles manuel fragile | Utiliser le même pattern `_loadingCount` que `/agent` ou `forkJoin` |
| P3 | **Bandeau d'activation messagerie jamais affiché** | `/student/dashboard` | `showOnboardingStatus = false` par défaut, jamais mis à `true` | Vérifier la logique d'affichage |
| P3 | **Types de documents incohérents** | `/student/documents` vs `dossier.ts` | 14 types dans `documents.ts`, 12 dans `dossier.ts` (`PASSPORT` manquant) | Unifier dans un seul enum/constante partagée |
| P3 | **Notifications étudiant** | `/student/notifications` | "Notifications chargées" affiché à chaque chargement (intrusif) ; `contactAgent()` ne navigue pas | Retirer le toast, faire naviguer vers `/messaging` |
| P3 | **`/admin/dossiers` — doublon HTTP** | `/admin/dossiers` | `loadStats()` appelle un endpoint identique à `loadDossiers()` | Calculer les stats à partir des dossiers déjà chargés |
| P3 | **`/admin` bouton "Ajouter un étudiant" mort** | `/admin` | Sans `routerLink` ni `(click)` | Brancher vers la création |
| P3 | **`DialogService.showDossierApprovalConfirm()` non confirmé** | `/agent` | Existence des méthodes `showDossierApprovalConfirm/ReviewConfirm/RemovalConfirm` à vérifier | Vérifier — risque de `TypeError` runtime |
| P3 | **`rejectDossier()` utilise `window.prompt()`** | `/agent/dossier/:id` | Incohérent avec l'UX (modal custom partout ailleurs) | Remplacer par modal `DialogService` |
| P3 | **`deleteProfile()` sans confirmation mot de passe** | `/student/profile` | Suppression instantanée | Demander la saisie du mot de passe avant |
| P3 | **`/messaging/new` ignore `studentId`** | `/messaging/new` | `queryParam studentId` passé depuis GuarantorDashboard jamais lu | Pré-remplir le destinataire si présent |
| P3 | **Polling messagerie absent** | `/messaging/:id` | Nouveaux messages visibles seulement après rechargement | Brancher sur `sse-notification.service.ts` (déjà présent) |

---

## FONCTIONNALITÉS NON IMPLÉMENTÉES

| Fonctionnalité | Priorité | Statut Backend | Statut Frontend |
|---|---|---|---|
| **Vérification d'email à l'inscription** | Haute | ❌ Absent | ❌ Absent |
| **Refresh token JWT** | Haute | ❌ Absent (token unique 24h) | ❌ Absent |
| **Modification du mot de passe (profil)** | Haute | ❌ Absent | ❌ Absent |
| **Tests unitaires** | Haute | ❌ Aucun test | ❌ Aucun test |
| **Paiement réel (Stripe / CinetPay)** | Haute | ❌ Absent | ⚠️ Orange Money manuel via WhatsApp uniquement |
| **Pagination sur les listes** | Moyenne | ❌ Toutes listes chargées en bloc | ❌ Aucune pagination |
| **Recherche/filtre utilisateurs (admin) côté serveur** | Moyenne | ❌ Absent | ⚠️ Filtre côté client uniquement |
| **Certificats de langue (CRUD complet)** | Moyenne | ⚠️ Partiel (onboarding B2 uniquement) | ⚠️ Partiel |
| **Audit logs / RGPD / droit à l'oubli complet** | Moyenne | ⚠️ Soft-delete présent, audit logs absents | ❌ Absent |
| **Profil garant (endpoints dédiés)** | Moyenne | ⚠️ Mutualisé avec `guarant-assignments` | ⚠️ Mal routé |
| **Notifications SMS** | Basse | ❌ Absent | ❌ Absent |
| **Forum communautaire** | Basse | ❌ Absent | ❌ Absent |
| **Gestion des préférences utilisateur** | Basse | ❌ Absent | ❌ Absent |
| **Demandes d'admission universitaires** | Basse | ❌ Absent | ⚠️ Page statique informative |

---

## INCOHÉRENCES UI / CODE

| Priorité | Problème | Fichier(s) | Correction |
|---|---|---|---|
| P3 | **Emojis dans les titres** | `admin-dashboard.html` | `📋 👥 📊` au lieu de `<i class="fas ...">` — uniformiser sur FontAwesome |
| P3 | **Templates inline parent/garant** | `link-child.ts` + 5 autres | Composants sans fichier `.html` séparé — casse le pattern projet |
| P3 | **Couleur hardcodée** | Quelques `.css` admin | `color: #1A472A` direct au lieu de `var(--primary-green)` |
| P3 | **Manque `provideAnimations()`** | `app.config.ts` | Transitions CSS (modals, dropdowns) peuvent dysfonctionner sans le provider Angular |
| P3 | **`btn-primary` sur 2 actions différentes** | `admin-dashboard.html` | Deux actions visuellement identiques sans distinction |

---

## PLAN D'ACTION PRIORISÉ

### Phase 1 — Bloquant pour production

- [ ] **Paiement réel** (Stripe ou CinetPay) — **REPORTÉ** par l'utilisateur, Orange Money manuel conservé pour l'instant
- [x] **Vérification d'email à l'inscription** — **implémentée** (mode « avertir seulement ») :
  - Backend : `EmailVerificationToken` (entity + repo), `EmailVerificationService` (request/verify/resend + cleanup planifié), `EmailService.sendEmailVerification()`, 2 nouveaux endpoints `/api/v1/auth/verify-email?token=` et `/api/v1/auth/resend-verification` (publics), trigger dans `register/student|parent|guarantor`. **Graceful degradation** : si SMTP désactivé, l'utilisateur est auto-vérifié pour ne pas bloquer le flow.
  - Frontend : champ `emailVerified` exposé dans `UserDto`, méthodes `verifyEmail/resendVerification/isEmailVerified` dans `AuthService`, route + page `/verify-email` (statut chargement / succès / erreur + formulaire de renvoi), nouveau composant `EmailVerificationBannerComponent` (bandeau orange sticky en haut de toutes les pages, masquable, avec bouton « Renvoyer l'email »). Le bandeau n'apparaît que si `emailVerified === false` strict — les comptes pré-existants (null/undefined) ne sont pas dérangés.
- [x] **Refresh token JWT** (sessions > 24h) — **sliding session** implémentée dans `JwtAuthentificationFilter.maybeSlideSession()` : si le token a < 50% TTL restant, un nouveau JWT (24h) est généré et le cookie `authToken` est ré-émis. Transparent côté client. Méthode `JwtService.getRemainingValiditySeconds()` ajoutée.
- [x] **`AdminService.isAdmin()`** côté front — délègue désormais à `AuthService.isAdmin()` (admin.service.ts L.236-238)
- [x] **Endpoint auto-assignation agent** — retiré (controller + service backend + service frontend), commentaire explicatif laissé en place
- [ ] **Tests unitaires** (backend + frontend) — **reporté** par l'utilisateur (à traiter en session dédiée)

### Phase 2 — Bugs fonctionnels importants

- [ ] **Documents agent pending/in-review** — implémenter (renvoient `List.of()` actuellement)
- [ ] **Contact-agent (backend)** — persister la demande au lieu du `REQ-` + timestamp
- [ ] **Contact-agent (frontend)** — utiliser `dossierId`, appeler l'API, gérer la sélection de pack
- [ ] **Lier-enfant** — envoyer `relationship` et `message` au backend
- [ ] **Préserver les documents** lors du rejet/approbation d'un dossier
- [ ] **Unifier la logique approve/reject** dans `DossierService` (les 3 services divergent)
- [ ] **URL images structures** — remplacer `window.location.host` par `environment.apiUrl`
- [ ] **Dashboard/profil garant** — créer un `GuarantorService` dédié, sortir d'`AdminService`
- [ ] **Onboarding** — attendre la réponse serveur avant la confirmation ; vraie progression HTTP
- [ ] **`@PreAuthorize` sans `ROLE_`** — uniformiser dans `guarent/`, `parent/`, `admin/`
- [ ] **Garant peut modifier l'assignation d'un autre** — vérifier l'assignataire dans `update()`
- [ ] **Race condition numérotation dossiers** — séquence DB ou `FOR UPDATE`
- [ ] **`@ManyToOne(optional=true)`** sur `VisaDossier.owner` — passer à `false`

### Phase 3 — Améliorations et nettoyage

- [ ] **Pagination** sur toutes les listes (backend + frontend)
- [ ] **Recherche/filtre côté serveur** (admin users)
- [ ] **Modification du mot de passe** depuis le profil
- [ ] **Logs d'audit RGPD complets**
- [ ] **Notifications SMS**
- [ ] **Gestion des préférences utilisateur**
- [ ] **Refactor `guarent` → `guarant`** (typo systématique)
- [ ] **Polling/SSE messagerie** — `sse-notification.service.ts` existe, le brancher sur `/messaging/:id`
- [ ] **Types de documents** — unifier `documents.ts` (14) et `dossier.ts` (12)
- [ ] **`provideAnimations()`** dans `app.config.ts`
- [ ] **Templates inline parent/garant** — extraire les `.html`
- [ ] **`rejectDossier()`** — remplacer `window.prompt()` par modal
- [ ] **`deleteProfile()`** — confirmation par mot de passe
- [ ] **`/messaging/new`** — pré-remplir le destinataire depuis `studentId`
- [ ] **`/admin/dossiers`** — supprimer le doublon `loadStats()`/`loadDossiers()`
- [ ] **`/admin`** — câbler le bouton "Ajouter un étudiant"
- [ ] **Endpoint debug, `System.out.println`** restants à reverifier hors `admin/`
- [ ] **Code d'activation messagerie** — ne plus le renvoyer au front
- [ ] **`StudentOnboardingController`** — utiliser `@AuthenticationPrincipal` au lieu de reconstruire le JWT
- [ ] **`B2CertificateRequestDto`** — déplacer dans `student.dto`
- [ ] **`DocumentService.repository()`** — supprimer (encapsulation)
- [ ] **Vérification propriétaire** avant upload document
- [ ] **Cast non sécurisé** dans `getDossierStatistics()` — DTO typé
- [ ] **Annotations `@Valid`** sur les DTOs d'inscription
- [ ] **Emojis admin-dashboard** — passer à FontAwesome

---

*Reste-à-faire consolidé le 27 mai 2026 — VisApp Famiglia*
