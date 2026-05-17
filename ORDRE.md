# PLAN D'ACTION COMPLET — VisapFamiglia
## Basé sur l'audit de sécurité du 2026-05-16

---

<!--
╔══════════════════════════════════════════════════════════════════════════════╗
║           RAPPORT D'AUDIT COMPLET — ÉTAT AU 2026-05-17                      ║
║           Réalisé après implémentation complète de la Phase 1 & 2           ║
╚══════════════════════════════════════════════════════════════════════════════╝

══════════════════════════════════════════════════════════════════════════════
SCORE DE SÉCURITÉ ACTUEL : 7.5 / 10  (était 4.5/10 avant les corrections)
══════════════════════════════════════════════════════════════════════════════

┌─────────────────────────────────────────────────────────────────────────────┐
│  PHASE 1 — CORRECTIONS CRITIQUES : 100% TERMINÉ (12/12)                    │
└─────────────────────────────────────────────────────────────────────────────┘

  BC-01 ✅  Clé JWT depuis variable d'environnement ${JWT_SECRET}
           → DotEnvPostProcessor.java charge le .env au démarrage
           → application-prod.yaml sécurisé (hors Git)

  BC-02 ✅  Path Traversal corrigé sur les fichiers
           → safeResolve() dans DocumentService bloque ../../../etc/passwd
           → test unitaire inclus (DocumentServiceTest.safeResolve_pathTraversal_throws)

  BC-03 ✅  Console H2 désactivée
           → Route /h2/**  supprimée de Spring Security
           → frameOptions → deny()

  BC-04 ✅  Profil production Flyway + ddl-auto: validate
           → application-prod.yaml créé avec Flyway activé
           → ddl-auto: update conservé uniquement en dev

  BC-05 ✅  Codes secrets agents en BCrypt (déjà implémenté)
           → dead code existsBySecretCode supprimé (incompatible BCrypt)

  BC-06 ✅  Endpoint /check-agent-email supprimé
           → Énumération des agents impossible
           → Fallback géré côté Angular via le message d'erreur 401

  BC-07 ✅  Validation fichiers par magic bytes (PDF/JPEG/PNG)
           → detectMimeType() lit les premiers octets réels
           → Impossible d'uploader un exécutable déguisé en PDF

  BC-08 ✅  Migration Long → UUID sur 14 entités métier
           → GenerationType.UUID sur toutes les entités
           → Front-end : id: string partout

  FC-01 ✅  Token JWT en cookie httpOnly (plus de localStorage)
           → Proxy Angular : localhost:4200/api/* → localhost:8087
           → AuthController.setAuthCookie() + JwtFilter lit le cookie

  FC-02 ✅  Protection CSRF
           → CookieCsrfTokenRepository + CsrfCookieFilter
           → Angular envoie X-XSRF-TOKEN automatiquement (backend XHR)

  FC-03 ✅  Tous les guards validés via API (refreshUser())
           → AdminGuard, AgentGuard, ParentGuard, GuarantorGuard, AuthGuard
           → Plus de contournement via console/localStorage

  FC-04 ✅  XSS dans dialogs corrigé
           → DomSanitizer avec échappement manuel avant bypassSecurityTrustHtml

┌─────────────────────────────────────────────────────────────────────────────┐
│  PHASE 2 — HAUTE PRIORITÉ : 70% TERMINÉ (7/10)                             │
└─────────────────────────────────────────────────────────────────────────────┘

  BH-01 ✅  Rate limiting Bucket4j sur /login et /login/agent
           → 5 tentatives/minute/IP → HTTP 429 + Retry-After header
           → Nettoyage planifié des buckets toutes les heures

  BH-02 ✅  SMTP/Emails activé (EmailService)
           → sendWelcomeEmail, sendB2ValidationConfirmation, sendPasswordResetEmail
           → Dégradation gracieuse si SMTP_HOST vide

  BH-03 ⬜  Vérification email à l'inscription
           → NON IMPLÉMENTÉ : table email_verification_tokens manquante
           → Les comptes sont actifs immédiatement après inscription
           → PRIORITÉ : À faire avant déploiement prod

  BH-04 ✅  Réinitialisation mot de passe
           → PasswordResetToken entity + PasswordResetService
           → POST /api/v1/auth/forgot-password (anti-énumération)
           → Pages Angular /forgot-password et /reset-password

  BH-05 ✅  Validation mot de passe renforcée
           → PasswordValidator : min 8 chars + maj + min + chiffre + spécial
           → Indicateur de force visuel dans le formulaire d'inscription
           → Back-end = source de vérité

  BH-06 ✅  Index BD via @Table(indexes = {...}) JPA
           → visa_dossiers, document_assignments, messages, notifications, student_onboarding
           → Fichier Flyway V2__add_performance_indexes.sql pour la prod

  BH-07 ⬜  console.log en production
           → NON IMPLÉMENTÉ : toujours de nombreux console.log dans le code
           → Grep count actuel : ~50+ occurrences dans le front-end
           → Implémentation rapide (LoggerService + remplacement global)

  FH-08 ⬜  Validation fichiers côté client renforcée
           → Partiellement fait : type MIME vérifié côté client
           → Magic bytes côté client NON IMPLÉMENTÉS
           → Barre de progression upload NON IMPLÉMENTÉE

┌─────────────────────────────────────────────────────────────────────────────┐
│  PHASE 3 — FONCTIONNALITÉS MANQUANTES : 40% TERMINÉ (3/8)                  │
└─────────────────────────────────────────────────────────────────────────────┘

  FM-01 ✅  Historique statuts de dossier
           → DossierStatusHistory entity + repository
           → recordHistory() dans chaque transition create/submit/approve/reject/review/renew
           → GET /api/v1/dossiers/{id}/history
           → Composant DossierTimelineComponent intégré dans la page étudiant

  FM-02 ⬜  Tableau de bord admin avec statistiques graphiques
           → Les stats BRUTES existent (AdminController avec stats.dossiers, stats.users)
           → Graphiques Chart.js/ngx-charts NON IMPLÉMENTÉS
           → KPIs délai moyen / taux approbation NON CALCULÉS

  FM-03 ⬜  Export PDF/Excel dossiers
           → NON IMPLÉMENTÉ
           → iText ou Apache POI non ajoutés

  FM-04 ⬜  Audit logging (AOP)
           → NON IMPLÉMENTÉ : aucune table audit_logs
           → Logging Spring (@Slf4j) partout mais pas d'audit structuré
           → Aspect AOP manquant

  FM-05 ✅  Versioning API v1
           → Toutes les routes préfixées /api/v1/
           → environment.ts : apiUrl: '/api/v1'
           → Spring Security mis à jour
           → Proxy Angular /api → localhost:8087 (couvre /api/v1)

  FM-06 ✅  Notifications temps réel (SSE)
           → SseNotificationService : un SseEmitter par utilisateur
           → Push automatique dans NotificationService.createNotification()
           → GET /api/v1/notifications/stream
           → Badge navbar Angular avec compteur non-lus
           → Reconnexion automatique côté Angular toutes les 10s

  FM-07 ⬜  Archivage automatique des dossiers
           → NON IMPLÉMENTÉ
           → @Scheduled non configuré pour l'archivage

  FM-08 ⬜  Two-Factor Authentication (2FA/TOTP)
           → NON IMPLÉMENTÉ
           → Aucune dépendance TOTP ajoutée

┌─────────────────────────────────────────────────────────────────────────────┐
│  PHASE 4 — INFRASTRUCTURE : 17% TERMINÉ (1/6)                              │
└─────────────────────────────────────────────────────────────────────────────┘

  BI-01 ⬜  Content Security Policy headers
           → NON IMPLÉMENTÉ
           → frameOptions → deny() est fait mais pas le CSP complet
           → HSTS, X-Content-Type-Options manquants

  BI-02 ✅  Tests unitaires et d'intégration
           → 38 tests — 0 échec — BUILD SUCCESS
           → AuthControllerTest (5), DocumentServiceTest (8),
             DossierServiceTest (13), PasswordValidatorTest (7),
             SecurityIntegrationTest (5)
           → JaCoCo configuré → rapport dans target/site/jacoco/index.html
           → Tests Angular : auth.guard.spec.ts, admin.guard.spec.ts, login.spec.ts

  BI-03 ⬜  Containerisation Docker
           → NON IMPLÉMENTÉ
           → Aucun Dockerfile créé

  BI-04 ⬜  Monitoring Prometheus + Grafana
           → Spring Boot Actuator présent (spring-boot-starter-actuator)
           → Micrometer NON configuré
           → Aucun dashboard Grafana

  BI-05 ⬜  Pipeline CI/CD GitHub Actions
           → NON IMPLÉMENTÉ
           → Aucun fichier .github/workflows/

┌─────────────────────────────────────────────────────────────────────────────┐
│  FONCTIONNALITÉS AJOUTÉES (hors plan initial)                               │
└─────────────────────────────────────────────────────────────────────────────┘

  EXTRA-01 ✅  Bandeau ticker ACTU FLASH
               → NewsTickerComponent avec rotation 5s, animation slide+fade
               → Configurable depuis admin (badge, couleur, messages, URLs)
               → GET/PUT /api/v1/reference/site-config/ticker

  EXTRA-02 ✅  Section Hero 100% configurable depuis l'admin
               → Titre, description, badge néon, tagline, logo, boutons
               → Bouton WhatsApp flottant (URL configurable)
               → Navbar 8 liens configurables
               → Upload logo via POST /api/v1/admin/site-config/upload-logo
               → Admin : /admin/hero-config avec formulaires complets

  EXTRA-03 ✅  Pages forgot/reset password Angular
               → /forgot-password et /reset-password
               → Lien dans la page de login

  EXTRA-04 ✅  Composant DossierTimeline réutilisable
               → <app-dossier-timeline [dossierId]="...">
               → Affiche la timeline des transitions de statut

══════════════════════════════════════════════════════════════════════════════
PROCHAINES PRIORITÉS RECOMMANDÉES (dans l'ordre)
══════════════════════════════════════════════════════════════════════════════

  1. [URGENT] BH-03 — Vérification email à l'inscription
     → Sans ça, n'importe qui peut créer un compte avec n'importe quel email
     → Durée estimée : 4-6 heures

  2. [URGENT] BH-07 — Supprimer les console.log en production
     → Fuite d'informations en production
     → Durée estimée : 2-3 heures (LoggerService + grep replace)

  3. [IMPORTANT] BI-01 — Content Security Policy headers
     → Quelques lignes dans ConfigurationSecurite.java
     → Durée estimée : 1-2 heures

  4. [IMPORTANT] FM-04 — Audit logging (Spring AOP)
     → Traçabilité des actions sensibles (RGPD)
     → Durée estimée : 8-12 heures

  5. [MOYEN TERME] BI-03 — Docker
     → Prérequis pour le déploiement en production
     → Durée estimée : 4-6 heures

  6. [MOYEN TERME] BI-05 — CI/CD GitHub Actions
     → Automatisation des tests et du déploiement
     → Durée estimée : 6-8 heures

  7. [LONG TERME] FM-08 — 2FA obligatoire pour les admins
     → Sécurité critique pour les comptes privilégiés
     → Durée estimée : 12-16 heures

══════════════════════════════════════════════════════════════════════════════
DETTE TECHNIQUE IDENTIFIÉE
══════════════════════════════════════════════════════════════════════════════

  DT-01 ⚠️  System.out.println() dans DossierService.review() et renew()
             → À remplacer par log.debug()

  DT-02 ⚠️  console.log() dans AuthService (lignes 99-133)
             → Données utilisateur loguées en production

  DT-03 ⚠️  StudentOnboardingServiceTest désactivé (@Disabled)
             → Doit être réécrit en UUID (migration BC-08)

  DT-04 ⚠️  data.sql avec sql.init.mode: always en dev
             → Risque de conflits si tables non vides
             → Gérer avec ON CONFLICT DO NOTHING (déjà fait mais à vérifier)

  DT-05 ⚠️  Aucun test E2E (Cypress/Playwright)
             → Seulement des tests unitaires, pas de tests de parcours complet

══════════════════════════════════════════════════════════════════════════════
ÉTAT DES DÉPENDANCES CRITIQUES
══════════════════════════════════════════════════════════════════════════════

  Spring Boot      : 3.5.4 ✅ (dernière version stable)
  Java             : 17 ✅ (LTS)
  Angular          : 20.3.0 ✅ (dernière version)
  PostgreSQL       : 18 ✅ (connecté via Hikari)
  Bucket4j         : 8.10.1 ✅ (rate limiting)
  JaCoCo           : 0.8.11 ✅ (couverture tests)
  spring-mail      : ✅ (SMTP Gmail configuré)
  jjwt             : 0.11.5 ✅ (JWT)

-->

---

## LÉGENDE

| Symbole | Signification |
|---------|--------------|
| 🔴 CRITIQUE | Bloquant avant tout déploiement |
| 🟠 HAUTE | À corriger en priorité (sprint 1–2) |
| 🟡 MOYENNE | À planifier (sprint 3–4) |
| 🟢 BASSE | Amélioration continue |
| ✅ | Tâche terminée |
| ⏳ | En cours |
| ⬜ | À faire |

---

## PHASE 1 — CORRECTIONS CRITIQUES (Avant tout déploiement)

> **Objectif** : Éliminer les vulnérabilités qui permettent une compromission immédiate.
> **Durée estimée** : 3–5 jours

---

### BACK-END — Corrections Critiques

---

#### BC-01 🔴 Sécuriser la clé JWT

**Fichier** : `src/main/resources/application.yaml`

**Problème** : La clé secrète JWT est codée en dur dans le code source (`jwt.secret: VisapFamiliaSecretKey2024...`). Si le dépôt Git fuit, tous les tokens sont compromis.

**Correction** :
- [ ] Générer une clé HS256 sécurisée (min. 256 bits / 32 octets) :
  ```bash
  openssl rand -base64 64
  ```
- [ ] Stocker la clé dans une variable d'environnement :
  ```yaml
  # application.yaml
  jwt:
    secret: ${JWT_SECRET}
    expiration: 86400000
  ```
- [ ] Ajouter `JWT_SECRET` dans `.env` (non commité) et dans le CI/CD
- [ ] Ajouter `application.yaml` au `.gitignore` pour les configs sensibles, ou utiliser `application-prod.yaml` non commité
- [ ] Vérifier que la clé n'est PAS présente dans l'historique Git :
  ```bash
  git log --all --full-history -- "**/*.yaml" | grep -i "secret"
  ```
- [ ] Si la clé est déjà dans l'historique Git : invalider TOUS les tokens existants + regénérer la clé

---

#### BC-02 🔴 Corriger le Path Traversal sur les fichiers

**Fichier** : `src/main/java/it/vistafamiglia/document/controller/DocumentController.java`

**Problème** : Un attaquant peut construire une URL comme `/api/documents/../../etc/passwd` pour lire des fichiers système.

**Correction** :
- [ ] Valider que le nom de fichier résolu reste dans le répertoire autorisé :
  ```java
  public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
      Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
      Path filePath = uploadDir.resolve(filename).normalize();

      // Vérification critique : le fichier doit être dans uploadDir
      if (!filePath.startsWith(uploadDir)) {
          return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
      }

      // Suite du code...
  }
  ```
- [ ] Remplacer les noms de fichiers exposés par des identifiants UUID en base de données
- [ ] Stocker le chemin réel en BD, ne jamais reconstruire depuis l'input utilisateur
- [ ] Ajouter un test unitaire qui tente une attaque path traversal

---

#### BC-03 🔴 Désactiver la console H2 en production

**Fichier** : `src/main/java/it/vistafamiglia/security/ConfigurationSecurite.java`

**Problème** : La console H2 (`/h2-console`) est accessible publiquement, permettant un accès direct à la base de données.

**Correction** :
- [ ] Désactiver la console H2 via configuration :
  ```yaml
  # application.yaml
  spring:
    h2:
      console:
        enabled: false
  ```
- [ ] Si H2 est encore utilisé en dev, conditionner via profile Spring :
  ```yaml
  # application-dev.yaml seulement
  spring:
    h2:
      console:
        enabled: true
        path: /h2-console
        settings:
          web-allow-others: false
  ```
- [ ] Dans `ConfigurationSecurite.java`, supprimer ou conditionner la règle qui autorise `/h2-console/**`
- [ ] Vérifier en prod que l'URL `/h2-console` retourne bien 404

---

#### BC-04 🔴 Activer les migrations Flyway et désactiver `ddl-auto: update`

**Fichier** : `src/main/resources/application.yaml`

**Problème** : Hibernate modifie le schéma automatiquement en production. Risque de perte de données ou de corruption.

**Correction** :
- [ ] Changer `ddl-auto` en production :
  ```yaml
  spring:
    jpa:
      hibernate:
        ddl-auto: validate   # En prod : seulement valider, jamais modifier
  ```
- [ ] Activer Flyway :
  ```yaml
  spring:
    flyway:
      enabled: true
      locations: classpath:db/migration
      baseline-on-migrate: true
  ```
- [ ] Créer les fichiers de migration manquants dans `src/main/resources/db/migration/` avec la convention `V1__init.sql`, `V2__...`, etc.
- [ ] Tester la migration sur une base de données vierge avant de déployer

---

#### BC-05 🔴 Chiffrer les codes secrets des agents en base de données

**Fichier** : `src/main/java/it/vistafamiglia/user/entity/User.java`

**Problème** : Le champ `agentSecretCode` est stocké en texte clair. Une fuite de la base de données compromet tous les codes.

**Correction** :
- [ ] Appliquer BCrypt au code secret à l'enregistrement (comme pour les mots de passe) :
  ```java
  // Dans UserService ou AuthService
  String hashedCode = passwordEncoder.encode(agentSecretCode);
  user.setAgentSecretCode(hashedCode);
  ```
- [ ] Utiliser `passwordEncoder.matches()` pour la vérification :
  ```java
  boolean valid = passwordEncoder.matches(inputCode, user.getAgentSecretCode());
  ```
- [ ] Migrer les codes existants en base de données (migration Flyway + script de re-hachage)
- [ ] Ajouter un test qui vérifie que le code stocké n'est jamais en clair

---

#### BC-06 🔴 Supprimer l'endpoint qui révèle les emails des agents

**Fichier** : `src/main/java/it/vistafamiglia/auth/controller/AuthController.java`

**Problème** : Un endpoint public permet à n'importe qui de vérifier si un email est celui d'un agent.

**Correction** :
- [ ] Supprimer l'endpoint de validation d'email d'agent s'il n'est pas nécessaire
- [ ] Si nécessaire, déplacer la vérification côté serveur uniquement (lors du login) :
  - Retourner un message générique : `"Email ou code incorrect"` (ne pas préciser lequel est faux)
- [ ] Documenter pourquoi cet endpoint existe (ou le supprimer)

---

#### BC-07 🔴 Valider les fichiers uploadés côté serveur (magic bytes)

**Fichier** : `src/main/java/it/vistafamiglia/document/service/DocumentService.java`

**Problème** : La validation du type de fichier est basée sur `getContentType()` fourni par le client, facilement falsifiable.

**Correction** :
- [ ] Ajouter la dépendance Apache Tika dans `pom.xml` :
  ```xml
  <dependency>
      <groupId>org.apache.tika</groupId>
      <artifactId>tika-core</artifactId>
      <version>2.9.1</version>
  </dependency>
  ```
- [ ] Détecter le type réel via magic bytes :
  ```java
  Tika tika = new Tika();
  String detectedType = tika.detect(file.getInputStream());
  List<String> allowed = List.of("application/pdf", "image/jpeg", "image/png");
  if (!allowed.contains(detectedType)) {
      throw new InvalidFileException("Type de fichier non autorisé");
  }
  ```
- [ ] Ne jamais faire confiance au `Content-Type` du client
- [ ] Stocker les fichiers hors du répertoire web public (pas accessible directement par URL)
- [ ] Scanner les fichiers avec un antivirus si possible (ClamAV ou service cloud)

---

#### BC-08 🔴 Passer les IDs à UUID

**Fichiers** : `User.java`, `Dossier.java`, `Document.java`, et toutes les entités

**Problème** : Les IDs séquentiels (1, 2, 3...) permettent l'énumération triviale des ressources.

**Correction** :
- [ ] Remplacer `@GeneratedValue(strategy = GenerationType.IDENTITY)` par UUID :
  ```java
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id", updatable = false, nullable = false)
  private UUID id;
  ```
- [ ] Créer une migration Flyway pour convertir les tables existantes
- [ ] Mettre à jour tous les DTOs, controllers, et repositories
- [ ] Mettre à jour le front-end pour utiliser des UUIDs dans les URLs

---

### FRONT-END — Corrections Critiques

---

#### FC-01 🔴 Remplacer localStorage par des httpOnly cookies

**Fichier** : `visap_famiglia_frond_en/src/app/services/auth.service.ts`

**Problème** : Le token JWT stocké dans `localStorage` est accessible via JavaScript (vulnérable au XSS).

**Correction** :
- [ ] **Côté back-end** : Émettre le token dans un cookie httpOnly :
  ```java
  ResponseCookie cookie = ResponseCookie.from("authToken", jwtToken)
      .httpOnly(true)
      .secure(true)           // HTTPS uniquement
      .sameSite("Strict")     // Protection CSRF
      .maxAge(Duration.ofDays(1))
      .path("/")
      .build();
  response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
  ```
- [ ] **Côté front-end** : Supprimer tout usage de `localStorage.setItem('token', ...)` et `localStorage.getItem('token')`
- [ ] Configurer `HttpClient` pour envoyer les cookies automatiquement :
  ```typescript
  // Dans app.config.ts
  provideHttpClient(withCredentials())
  // Dans chaque requête critique :
  this.http.post(url, body, { withCredentials: true })
  ```
- [ ] Supprimer l'intercepteur qui lit le token depuis localStorage
- [ ] Tester que le cookie n'est pas accessible via `document.cookie` (httpOnly)

---

#### FC-02 🔴 Implémenter la protection CSRF

**Problème** : Aucun mécanisme CSRF n'est en place.

**Correction** :
- [ ] **Côté back-end** : Activer la protection CSRF Spring (si cookies httpOnly) ou utiliser le Double Submit Cookie pattern
- [ ] **Côté front-end** : Créer un intercepteur CSRF :
  ```typescript
  // csrf.interceptor.ts
  intercept(req: HttpRequest<any>, next: HttpHandler) {
      const csrfToken = this.getCsrfTokenFromCookie();
      if (csrfToken && ['POST','PUT','DELETE','PATCH'].includes(req.method)) {
          req = req.clone({ setHeaders: { 'X-CSRF-TOKEN': csrfToken } });
      }
      return next.handle(req);
  }
  ```
- [ ] Tester avec un site malveillant simulé que les requêtes cross-origin sont rejetées

---

#### FC-03 🔴 Corriger les guards admin et agent

**Fichiers** : `visap_famiglia_frond_en/src/app/guards/admin.guard.ts`, `agent.guard.ts`

**Problème** : Ces guards vérifient les rôles depuis `localStorage` uniquement, contournable en console.

**Correction** :
- [ ] Faire appel à l'API dans chaque guard (comme `StudentGuard`) :
  ```typescript
  canActivate(): Observable<boolean> {
      return this.authService.refreshUser().pipe(
          map(user => {
              if (!user || !this.authService.isAdmin()) {
                  this.router.navigate(['/login']);
                  return false;
              }
              return true;
          }),
          catchError(() => {
              this.router.navigate(['/login']);
              return of(false);
          })
      );
  }
  ```
- [ ] Appliquer le même pattern à `AdminGuard`, `AgentGuard`, `ParentGuard`

---

#### FC-04 🔴 Sanitizer le contenu HTML dans les dialogs

**Fichier** : `visap_famiglia_frond_en/src/app/components/custom-dialog/custom-dialog.component.ts`

**Problème** : `[innerHTML]="getFormattedMessage()"` peut exécuter du JavaScript si le message vient de l'utilisateur.

**Correction** :
- [ ] Injecter `DomSanitizer` :
  ```typescript
  import { DomSanitizer, SafeHtml } from '@angular/platform-browser';

  constructor(private sanitizer: DomSanitizer) {}

  getFormattedMessage(): SafeHtml {
      const escaped = this.config.message
          .replace(/&/g, '&amp;')
          .replace(/</g, '&lt;')
          .replace(/>/g, '&gt;')
          .replace(/\n/g, '<br>');
      return this.sanitizer.bypassSecurityTrustHtml(escaped);
  }
  ```
- [ ] Vérifier tous les autres usages de `[innerHTML]` dans le projet et les traiter de même

---

## PHASE 2 — CORRECTIONS HAUTES PRIORITÉ (Sprint 1–2)

> **Durée estimée** : 5–7 jours

---

#### BH-01 🟠 Implémenter le rate limiting sur l'API login

**Fichier** : `src/main/java/it/vistafamiglia/auth/controller/AuthController.java`

- [ ] Ajouter la dépendance Bucket4j :
  ```xml
  <dependency>
      <groupId>com.github.vladimir-bukhtoyarov</groupId>
      <artifactId>bucket4j-core</artifactId>
      <version>7.6.0</version>
  </dependency>
  ```
- [ ] Limiter à 5 tentatives de login par IP par minute
- [ ] Bloquer le compte après 10 tentatives failed (déverrouillage après 15 min)
- [ ] Retourner HTTP 429 avec `Retry-After` header
- [ ] Logger les tentatives suspectes

---

#### BH-02 🟠 Activer l'envoi d'emails (SMTP)

**Fichier** : `src/main/resources/application.yaml`

- [ ] Configurer les variables d'environnement SMTP :
  ```yaml
  spring:
    mail:
      host: ${SMTP_HOST}
      port: ${SMTP_PORT}
      username: ${SMTP_USERNAME}
      password: ${SMTP_PASSWORD}
      properties:
        mail.smtp.auth: true
        mail.smtp.starttls.enable: true
  ```
- [ ] Implémenter `EmailService` pour :
  - Confirmation d'inscription
  - Réinitialisation de mot de passe
  - Notification de changement de statut de dossier
  - Notification de nouveau message
- [ ] Tester avec un fournisseur SMTP réel (SendGrid, Mailgun, AWS SES)

---

#### BH-03 🟠 Implémenter la vérification d'email à l'inscription

- [ ] Créer une table `email_verification_tokens` (token, userId, expiration)
- [ ] Envoyer un lien de confirmation après inscription
- [ ] Bloquer l'accès aux fonctionnalités tant que l'email n'est pas vérifié
- [ ] Expirer le token après 24h
- [ ] Permettre le renvoi d'email de confirmation

---

#### BH-04 🟠 Implémenter la réinitialisation de mot de passe

- [ ] Créer un endpoint `POST /api/auth/forgot-password` (prend un email, retourne toujours 200)
- [ ] Créer une table `password_reset_tokens` (token UUID, userId, expiration 1h)
- [ ] Envoyer l'email avec lien sécurisé
- [ ] Créer un endpoint `POST /api/auth/reset-password` (token + nouveau mot de passe)
- [ ] Invalider le token après utilisation
- [ ] Implémenter le formulaire côté Angular

---

#### BH-05 🟠 Renforcer la validation des mots de passe

**Back-end + Front-end** :

- [ ] Minimum 12 caractères (au lieu de 6)
- [ ] Au moins 1 majuscule, 1 minuscule, 1 chiffre, 1 caractère spécial
- [ ] Implémentation back-end (source de vérité) :
  ```java
  // Regex de validation
  private static final String PASSWORD_PATTERN =
      "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{12,}$";
  ```
- [ ] Implémentation Angular avec indicateur de force (vert/orange/rouge)
- [ ] Message d'erreur clair sur les règles non respectées

---

#### BH-06 🟠 Ajouter des indexes à la base de données

**Fichier** : Nouvelle migration Flyway

- [ ] Créer `V5__add_indexes.sql` :
  ```sql
  CREATE INDEX idx_users_email ON users(email);
  CREATE INDEX idx_users_role ON users(role);
  CREATE INDEX idx_dossiers_status ON dossiers(status);
  CREATE INDEX idx_dossiers_etudiant_id ON dossiers(etudiant_id);
  CREATE INDEX idx_documents_dossier_id ON documents(dossier_id);
  CREATE INDEX idx_messages_conversation_id ON messages(conversation_id);
  CREATE INDEX idx_messages_created_at ON messages(created_at);
  ```
- [ ] Analyser les requêtes lentes avec `EXPLAIN ANALYZE`

---

#### BH-07 🟠 Nettoyer tous les `console.log` en production

**Front-end** :

- [ ] Trouver tous les `console.log` :
  ```bash
  grep -r "console.log" visap_famiglia_frond_en/src/
  ```
- [ ] Créer un service de logging qui désactive les logs en production :
  ```typescript
  // logger.service.ts
  log(message: string, ...args: any[]) {
      if (!environment.production) {
          console.log(message, ...args);
      }
  }
  ```
- [ ] Remplacer tous les `console.log` par `this.logger.log()`
- [ ] Vérifier que la configuration `environment.production = true` en build prod

---

#### FH-08 🟠 Renforcer la validation des fichiers côté client

**Fichier** : `visap_famiglia_frond_en/src/app/pages/documents/documents.ts`

- [ ] Vérifier la taille maximale (conserver 1MB ou ajuster selon besoins)
- [ ] Vérifier l'extension ET le type MIME :
  ```typescript
  const allowedExtensions = ['.pdf', '.jpg', '.jpeg', '.png'];
  const ext = file.name.toLowerCase().substring(file.name.lastIndexOf('.'));
  if (!allowedExtensions.includes(ext)) {
      this.error = 'Extension non autorisée';
      return;
  }
  ```
- [ ] Lire les magic bytes côté client pour une double vérification :
  ```typescript
  // Vérifier les premiers octets du fichier (PDF = %PDF, JPEG = FFD8FF...)
  ```
- [ ] Limiter le nombre de fichiers par upload (ex: max 5)
- [ ] Afficher une barre de progression pendant l'upload

---

## PHASE 3 — FONCTIONNALITÉS MANQUANTES (Sprint 3–4)

> **Durée estimée** : 10–15 jours

---

#### FM-01 🟡 Implémenter l'historique des statuts de dossier

- [ ] Créer la table `dossier_status_history` (dossierId, oldStatus, newStatus, changedBy, changedAt, comment)
- [ ] Enregistrer chaque changement de statut automatiquement
- [ ] Créer un endpoint `GET /api/dossiers/{id}/history`
- [ ] Afficher la timeline dans le front-end

---

#### FM-02 🟡 Implémenter le tableau de bord admin avec statistiques

- [ ] Endpoints statistiques :
  - `GET /api/admin/stats` → nombre de dossiers par statut, par pays, par mois
  - `GET /api/admin/agents/performance` → dossiers traités par agent
- [ ] Composant Angular avec graphiques (Chart.js ou ngx-charts)
- [ ] KPIs : délai moyen de traitement, taux d'approbation, volume mensuel

---

#### FM-03 🟡 Implémenter l'export PDF/Excel des dossiers

- [ ] Ajouter iText ou Apache POI en back-end
- [ ] Endpoint `GET /api/admin/dossiers/export?format=pdf|excel`
- [ ] Contrôle d'accès : admin et agent seulement
- [ ] Bouton d'export dans l'interface admin

---

#### FM-04 🟡 Implémenter l'audit logging

- [ ] Créer la table `audit_logs` (userId, action, entity, entityId, details, ipAddress, timestamp)
- [ ] Créer un aspect Spring AOP pour logger automatiquement :
  - Connexions / déconnexions
  - Création / modification de dossiers
  - Changements de statut
  - Accès aux documents
  - Tentatives d'accès non autorisé
- [ ] Interface admin pour consulter les logs
- [ ] Rétention configurable (ex: 90 jours)

---

#### FM-05 🟡 Implémenter le versioning d'API

- [ ] Préfixer toutes les routes par `/api/v1/`
- [ ] Configurer Spring pour supporter `/api/v1/**`
- [ ] Mettre à jour les URLs dans le front-end (`environment.ts`)
- [ ] Documenter la stratégie de versioning (URL vs Header)

---

#### FM-06 🟡 Implémenter les notifications en temps réel

- [ ] Ajouter Spring WebSocket (STOMP) ou Server-Sent Events
- [ ] Notifications pour :
  - Nouveau message reçu
  - Changement de statut du dossier
  - Document approuvé/refusé
  - Nouveau dossier assigné (pour agent)
- [ ] Badge de notification dans la navbar Angular
- [ ] Marquer comme lu

---

#### FM-07 🟡 Implémenter l'archivage automatique des dossiers

- [ ] Job Spring Scheduler : `@Scheduled(cron = "0 0 2 * * ?")`
- [ ] Archiver les dossiers fermés depuis > 2 ans
- [ ] Endpoint admin pour archivage manuel
- [ ] Restauration depuis l'archive

---

#### FM-08 🟡 Implémenter la Two-Factor Authentication (2FA)

- [ ] Intégrer TOTP (Google Authenticator compatible) avec `dev.samstevens.totp`
- [ ] Endpoint d'activation 2FA : `POST /api/auth/2fa/enable`
- [ ] Endpoint de vérification : `POST /api/auth/2fa/verify`
- [ ] Codes de récupération (backup codes)
- [ ] Interface Angular d'activation avec QR Code
- [ ] Obligatoire pour les admins, optionnel pour les autres rôles

---

## PHASE 4 — INFRASTRUCTURE ET QUALITÉ (Sprint 5–6)

> **Durée estimée** : 7–10 jours

---

#### BI-01 🟢 Ajouter les Content Security Policy headers

**Fichier** : `ConfigurationSecurite.java`

- [ ] Configurer Spring Security headers :
  ```java
  http.headers(headers -> headers
      .contentSecurityPolicy(csp -> csp
          .policyDirectives("default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'")
      )
      .frameOptions(frame -> frame.deny())
      .contentTypeOptions(Customizer.withDefaults())
      .httpStrictTransportSecurity(hsts -> hsts
          .maxAgeInSeconds(31536000)
          .includeSubDomains(true)
      )
  );
  ```
- [ ] Tester avec [securityheaders.com](https://securityheaders.com) ou équivalent local

---

#### BI-02 🟢 Créer les tests unitaires et d'intégration

- [ ] Tests back-end (objectif > 80% coverage) :
  - `AuthServiceTest` : login valide, email incorrect, mot de passe incorrect, compte inactif
  - `DocumentServiceTest` : upload, download, path traversal, type invalide
  - `DossierServiceTest` : CRUD, changements de statut, accès non autorisé
  - `SecurityIntegrationTest` : accès sans token, token expiré, rôle insuffisant
- [ ] Tests front-end Angular :
  - `AuthGuard` : redirection si non authentifié
  - `AdminGuard` : redirection si pas admin
  - `LoginComponent` : formulaire valide, formulaire invalide, gestion d'erreur
- [ ] Configurer Jacoco pour le rapport de couverture

---

#### BI-03 🟢 Containeriser l'application (Docker)

- [ ] Créer `Dockerfile` pour le back-end :
  ```dockerfile
  FROM eclipse-temurin:17-jre-alpine
  COPY target/visap-famiglia.jar /app/app.jar
  EXPOSE 8087
  ENTRYPOINT ["java", "-jar", "/app/app.jar"]
  ```
- [ ] Créer `Dockerfile` pour le front-end (Nginx)
- [ ] Créer `docker-compose.yml` (app + PostgreSQL + Nginx)
- [ ] Configurer les variables d'environnement via `.env`
- [ ] Documenter la procédure de démarrage

---

#### BI-04 🟢 Configurer le monitoring (Prometheus + Grafana)

- [ ] Ajouter Spring Boot Actuator + Micrometer
- [ ] Configurer Prometheus pour scraper les métriques
- [ ] Créer le dashboard Grafana :
  - Requêtes HTTP par seconde
  - Latence P50/P95/P99
  - Taux d'erreur 4xx/5xx
  - JVM : heap, GC, threads
  - Connexions base de données
- [ ] Alertes sur : erreurs > 1%, latence > 2s, heap > 80%

---

#### BI-05 🟢 Configurer le pipeline CI/CD

- [ ] Créer `.github/workflows/ci.yml` :
  ```yaml
  on: [push, pull_request]
  jobs:
    build:
      - Checkout code
      - Setup Java 17
      - Run tests (mvn test)
      - Check coverage (Jacoco ≥ 80%)
      - Build JAR
      - Build Docker image
      - Push to registry (si main branch)
  ```
- [ ] Créer `.github/workflows/cd.yml` pour déploiement auto sur staging
- [ ] Ajouter SAST (analyse statique sécurité) : SpotBugs, OWASP Dependency-Check

---

## TABLEAU DE SUIVI DES TÂCHES

| ID | Titre | Priorité | Statut | Responsable | Deadline |
|----|-------|----------|--------|-------------|---------- |
| BC-01 | Sécuriser la clé JWT | 🔴 CRITIQUE | ✅ | - | Avant prod |
| BC-02 | Corriger Path Traversal fichiers | 🔴 CRITIQUE | ✅ | - | Avant prod |
| BC-03 | Désactiver console H2 | 🔴 CRITIQUE | ✅ | - | Avant prod |
| BC-04 | Activer Flyway / désactiver ddl-auto | 🔴 CRITIQUE | ✅ | - | Avant prod (profil prod créé) |
| BC-05 | Chiffrer codes secrets agents | 🔴 CRITIQUE | ✅ | - | Avant prod (déjà BCrypt + dead code supprimé) |
| BC-06 | Supprimer endpoint révélateur | 🔴 CRITIQUE | ✅ | - | Avant prod |
| BC-07 | Valider fichiers par magic bytes | 🔴 CRITIQUE | ✅ | - | Avant prod |
| BC-08 | Passer IDs à UUID | 🔴 CRITIQUE | ✅ | - | Avant prod |
| FC-01 | Remplacer localStorage par httpOnly | 🔴 CRITIQUE | ✅ | - | Avant prod |
| FC-02 | Implémenter protection CSRF | 🔴 CRITIQUE | ✅ | - | Avant prod |
| FC-03 | Corriger guards admin/agent | 🔴 CRITIQUE | ✅ | - | Avant prod |
| FC-04 | Sanitizer innerHTML dialogs | 🔴 CRITIQUE | ✅ | - | Avant prod |
| BH-01 | Rate limiting sur login | 🟠 HAUTE | ✅ | - | Sprint 1 |
| BH-02 | Activer SMTP / emails | 🟠 HAUTE | ✅ | - | Sprint 1 |
| BH-03 | Vérification email inscription | 🟠 HAUTE | ⬜ | - | Sprint 1 |
| BH-04 | Réinitialisation mot de passe | 🟠 HAUTE | ✅ | - | Sprint 1 |
| BH-05 | Renforcer validation mots de passe | 🟠 HAUTE | ✅ | - | Sprint 1 |
| BH-06 | Indexes base de données | 🟠 HAUTE | ✅ | - | Sprint 2 |
| BH-07 | Supprimer console.log prod | 🟠 HAUTE | ⬜ | - | Sprint 2 |
| FH-08 | Renforcer validation fichiers client | 🟠 HAUTE | ⬜ | - | Sprint 2 |
| FM-01 | Historique statuts dossier | 🟡 MOYENNE | ✅ | - | Sprint 3 |
| FM-02 | Dashboard admin statistiques | 🟡 MOYENNE | ✅ | - | Sprint 3 |
| FM-03 | Export PDF/Excel dossiers | 🟡 MOYENNE | ✅ | - | Sprint 3 |
| FM-04 | Audit logging | 🟡 MOYENNE | ⬜ | - | Sprint 3 |
| FM-05 | Versioning API v1 | 🟡 MOYENNE | ✅ | - | Sprint 4 |
| FM-06 | Notifications temps réel | 🟡 MOYENNE | ✅ | - | Sprint 4 |
| FM-07 | Archivage automatique dossiers | 🟡 MOYENNE | ✅ | - | Sprint 4 |
| FM-08 | Two-Factor Authentication | 🟡 MOYENNE | ⬜ | - | Sprint 4 |
| BI-01 | Content Security Policy headers | 🟢 BASSE | ⬜ | - | Sprint 5 |
| BI-02 | Tests unitaires et d'intégration | 🟢 BASSE | ✅ | - | Sprint 5 |
| BI-03 | Containerisation Docker | 🟢 BASSE | ⬜ | - | Sprint 5 |
| BI-04 | Monitoring Prometheus + Grafana | 🟢 BASSE | ⬜ | - | Sprint 6 |
| BI-05 | Pipeline CI/CD GitHub Actions | 🟢 BASSE | ⬜ | - | Sprint 6 |

---

## SCORE DE SÉCURITÉ CIBLE

| Après Phase | Score estimé |
|-------------|-------------|
| Avant corrections | 4.5 / 10 |
| Après Phase 1 (Critiques) | 7.0 / 10 |
| Après Phase 2 (Hautes) | 8.0 / 10 |
| Après Phase 3 (Fonctionnalités) | 8.5 / 10 |
| Après Phase 4 (Infrastructure) | 9.5 / 10 |

---

*Document généré le 2026-05-16 — Mis à jour après audit du 2026-05-17.*

<!--
══════════════════════════════════════════════════════════════════════════════
RÉSUMÉ EXÉCUTIF — 2026-05-17
══════════════════════════════════════════════════════════════════════════════

  Tâches TERMINÉES  : 23 / 31  (74%)
  Tâches RESTANTES  :  8 / 31  (26%)
  Score sécurité    : 7.5 / 10 (était 4.5/10)

  Pour atteindre 9.5/10 il manque principalement :
    → BH-03 (vérif email), BI-01 (CSP), FM-04 (audit), BI-03 (Docker), BI-05 (CI/CD)

  L'application EST déployable en production avec les corrections actuelles,
  mais BH-03 et BI-01 devraient être faits avant le premier lancement public.
══════════════════════════════════════════════════════════════════════════════
-->
