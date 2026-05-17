# GUIDE DE TEST COMPLET — VisApp Famiglia
**Version :** Post-Audit (Phases 1, 2, 3)
**Date :** 13 mai 2026
**Backend :** http://localhost:8087 | **Frontend :** http://localhost:4200
**Swagger :** http://localhost:8087/swagger-ui.html

---

## TABLE DES MATIÈRES

1. [Prérequis et démarrage](#1-prérequis-et-démarrage)
2. [Comptes de test à créer](#2-comptes-de-test-à-créer)
3. [BLOC A — Authentification](#bloc-a--authentification)
4. [BLOC B — Espace Étudiant](#bloc-b--espace-étudiant)
5. [BLOC C — Espace Administrateur](#bloc-c--espace-administrateur)
6. [BLOC D — Espace Agent](#bloc-d--espace-agent)
7. [BLOC E — Espace Parent](#bloc-e--espace-parent)
8. [BLOC F — Espace Garant](#bloc-f--espace-garant)
9. [BLOC G — Messagerie](#bloc-g--messagerie)
10. [BLOC H — Notifications](#bloc-h--notifications)
11. [BLOC I — Paiement (interface)](#bloc-i--paiement-interface)
12. [BLOC J — Pages publiques](#bloc-j--pages-publiques)
13. [BLOC K — Sécurité (tests des corrections Phase 1)](#bloc-k--sécurité-tests-des-corrections-phase-1)
14. [BLOC L — Régression générale](#bloc-l--régression-générale)
15. [Données de référence](#données-de-référence)

---

## 1. PRÉREQUIS ET DÉMARRAGE

### Base de données MySQL

```sql
-- Créer la base si elle n'existe pas
CREATE DATABASE IF NOT EXISTS visapp_famiglia_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Vérifier la connexion (config application.yaml)
-- URL     : jdbc:mysql://localhost:3306/visapp_famiglia_db
-- User    : root
-- Password: (vide par défaut)
```

### Démarrage des serveurs

```bash
# Backend Spring Boot (terminal 1)
cd c:\Users\djoua\Downloads\VisapFamiglia_back-end
mvnw.cmd spring-boot:run

# Frontend Angular (terminal 2)
cd c:\Users\djoua\Downloads\VisapFamiglia_back-end\visap_famiglia_frond_en
npm install
ng serve
```

### Vérification démarrage

- ✅ Backend OK : http://localhost:8087/actuator/health → `{"status":"UP"}`
- ✅ Swagger OK : http://localhost:8087/swagger-ui.html
- ✅ Frontend OK : http://localhost:4200 → page d'accueil VisApp Famiglia

---

## 2. COMPTES DE TEST À CRÉER

> Ces comptes doivent être créés **dans l'ordre indiqué**. L'admin est créé directement en DB, les autres via l'API.

### 2.1 Compte Admin — Insérer directement en base (PhpMyAdmin / MySQL Workbench)

> ⚠️ La colonne `phone` n'existe **pas** dans la table `users` (le téléphone est dans les tables de profil).
> Les rôles sont dans une table séparée `user_roles`.

**Étape 1 — Insérer l'utilisateur admin :**
```sql
INSERT INTO users (
  email, password_hash, first_name, last_name,
  account_activated, email_verified, premium_active,
  messaging_activated, created_at, updated_at
) VALUES (
  'admin@visapp.test',
  '$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q',
  'Super', 'Admin',
  1, 1, 0,
  0, NOW(), NOW()
);
```
> Le hash correspond au mot de passe **Admin@2026**.

**Étape 2 — Récupérer l'ID de l'admin :**
```sql
SELECT id FROM users WHERE email = 'admin@visapp.test';
-- Notez l'ID retourné (ex: 1)
```

**Étape 3 — Assigner le rôle ADMIN :**
```sql
INSERT INTO user_roles (user_id, role_name)
VALUES ([ID_RETOURNÉ], 'ROLE_ADMIN');
-- Remplacer [ID_RETOURNÉ] par l'ID obtenu à l'étape 2
```

**Vérification :**
```sql
SELECT u.id, u.email, ur.role_name
FROM users u
JOIN user_roles ur ON u.id = ur.user_id
WHERE u.email = 'admin@visapp.test';
```

---

### 2.2 Récapitulatif des comptes de test

| Rôle | Email | Mot de passe | Notes |
|---|---|---|---|
| ADMIN | admin@visapp.test | Admin@2026 | Créer en premier |
| AGENT | agent.marco@visapp.test | Agent@2026 | Créé par l'admin |
| ÉTUDIANT | etudiant.jean@visapp.test | Etudiant@2026 | Inscription via /register |
| PARENT | parent.marie@visapp.test | Parent@2026 | Inscription via /register |
| GARANT | garant.paul@visapp.test | Garant@2026 | Activé par l'admin |
| ÉTUDIANT 2 (mineur) | etudiant.minor@visapp.test | Minor@2026 | Né après 2008 |

**Code secret agent** (généré par le backend, noté lors de la création) :
```
CODE_AGENT_MARCO = [noter ici la valeur retournée lors de la création]
```

---

## BLOC A — AUTHENTIFICATION

### A1 — Inscription étudiant (frontend)

**URL :** http://localhost:4200/register

| Étape | Action | Valeur à saisir            | Résultat attendu |
|---|---|----------------------------|---|
| 1 | Choisir type de compte | ÉTUDIANT(E)                | Carte sélectionnée en vert |
| 2 | Remplir prénom | Jean                       | - |
| 3 | Remplir nom | Dupont                     | - |
| 4 | Remplir email | etudiant.jean@visapp.test  | - |
| 5 | Remplir téléphone | +237690000001              | - |
| 6 | Remplir mot de passe | Etudiant@2026+             | - |
| 7 | Confirmer mot de passe | Etudiant@2026+             | - |
| 8 | Cliquer "Continuer" | -                          | Redirection vers `/conditions` **SANS mot de passe dans l'URL** ✅ |
| 9 | Sur `/conditions` | Vérifier l'URL             | URL = `/conditions?type=ÉTUDIANT(E)&firstName=Jean&lastName=Dupont&email=...` — **PAS de password visible** ✅ |
| 10 | Cliquer "J'accepte les conditions" | -                          | Redirection vers `/verify-info` |
| 11 | Sur `/verify-info` | Remplir date de naissance  | 1998-05-15 |
| 12 | | Remplir pays de naissance  | Cameroun |
| 13 | | Sélectionner niveau études | Licence 3 |
| 14 | | Pays dépôt visa            | Italy |
| 15 | Cliquer "Créer mon compte" | -                          | Redirection vers `/onboarding` avec message succès ✅ |

**Vérification critique :** L'URL à aucun moment ne doit contenir `password=` ni `confirmPassword=`

---

### A2 — Inscription parent (frontend)

**URL :** http://localhost:4200/register

| Étape | Action | Valeur | Résultat |
|---|---|---|---|
| 1 | Choisir type | PARENT/TUTEUR | - |
| 2 | Remplir infos | Marie / Durand / parent.marie@visapp.test / +237690000002 / Parent@2026 | - |
| 3 | Cliquer "Continuer" → conditions | - | URL sans password ✅ |
| 4 | Accepter conditions | - | Vers `/verify-info` |
| 5 | Sur verify-info | Email étudiant : etudiant.jean@visapp.test | Champ "Email de l'étudiant" visible ✅ |
| 6 | Créer le compte | - | Redirection vers `/login` avec message succès |

---

### A3 — Inscription garant (frontend)

**URL :** http://localhost:4200/register

| Étape | Action | Valeur | Résultat |
|---|---|---|---|
| 1 | Choisir type | CONSEILLER/GARANT(E) | - |
| 2 | Remplir infos | Paul / Martin / garant.paul@visapp.test / +237690000003 / Garant@2026 | - |
| 3 | Sur verify-info | Organisation : "Cabinet Martin" / Poste : "Conseiller Financier" / Expérience : "5 ans" | Champs visibles ✅ |
| 4 | Créer le compte | - | Message : "Votre compte garant a été créé... activé par un administrateur" ✅ |

---

### A4 — Connexion étudiant (frontend)

**URL :** http://localhost:4200/login

| Étape | Action | Valeur | Résultat attendu |
|---|---|---|---|
| 1 | Saisir email | etudiant.jean@visapp.test | - |
| 2 | Saisir mot de passe | Etudiant@2026 | Champ "code secret" absent (pas un agent) ✅ |
| 3 | Cliquer "Se connecter" | - | Redirection vers `/onboarding` (B2 non validé) ✅ |

---

### A5 — Connexion admin (frontend)

| Étape | Action | Valeur | Résultat attendu |
|---|---|---|---|
| 1 | Email | admin@visapp.test | - |
| 2 | Mot de passe | Admin@2026 | - |
| 3 | Se connecter | - | Redirection vers `/admin` ✅ (et non vers `/`) |

---

### A6 — Connexion parent (frontend)

| Étape | Action | Résultat attendu |
|---|---|---|
| Connexion avec parent.marie@visapp.test | Parent@2026 | Redirection vers `/parent/dashboard` ✅ (et non vers `/`) |

---

### A7 — Connexion garant (frontend)

| Étape | Résultat attendu |
|---|---|
| Connexion garant.paul@visapp.test (avant activation) | Erreur : compte inactif |
| Connexion garant.paul@visapp.test (après activation admin) | Redirection vers `/guarantor/dashboard` ✅ |

---

### A8 — Connexion agent avec code secret (frontend)

> Créer l'agent depuis le dashboard admin d'abord (voir BLOC C)

| Étape | Action | Valeur | Résultat |
|---|---|---|---|
| 1 | Saisir email agent | agent.marco@visapp.test | Champ "Code d'accès" apparaît automatiquement ✅ |
| 2 | Saisir mot de passe | Agent@2026 | - |
| 3 | Saisir code secret | [CODE_AGENT_MARCO] | - |
| 4 | Se connecter | - | Redirection vers `/agent` ✅ |

---

### A9 — Test sécurité : tentative de création compte ADMIN (API)

```bash
curl -X POST http://localhost:8087/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "fake.admin@test.com",
    "password": "Test@123",
    "roles": ["ROLE_ADMIN"]
  }'
```
**Résultat attendu :** HTTP 400 — "La création de comptes ADMIN ou AGENT n'est pas autorisée" ✅

---

### A10 — Test sécurité : accès route protégée sans JWT (API)

```bash
curl http://localhost:8087/api/student/onboarding/status
```
**Résultat attendu :** HTTP 401 — non authentifié ✅ (et non 200 comme avant le fix)

---

## BLOC B — ESPACE ÉTUDIANT

### Prérequis : être connecté en tant qu'étudiant (etudiant.jean@visapp.test)

---

### B1 — Onboarding : soumettre le diplôme B2

**URL :** http://localhost:4200/onboarding

| Étape | Action | Valeur | Résultat |
|---|---|---|---|
| 1 | Choisir type de certificat | DELF | - |
| 2 | Saisir score (optionnel) | B2 - Score 72/100 | - |
| 3 | Sélectionner un fichier | Tout PDF < 5MB | Prévisualisation du nom de fichier |
| 4 | Cliquer "Soumettre" | - | Page de confirmation affichée **après** réponse serveur ✅ |
| 5 | Vérifier message | - | "Votre diplôme B2 a été soumis, en attente de validation" |
| 6 | Rafraîchir la page | - | État "En attente de validation" toujours affiché ✅ |

---

### B2 — Dashboard étudiant (avant validation B2)

**URL :** http://localhost:4200/student/dashboard (après redirection depuis onboarding)

| Vérification | Résultat attendu |
|---|---|
| Accès au dashboard bloqué tant que B2 non validé | Bandeau "Onboarding en cours" affiché |
| Aucune fuite mémoire setInterval | Naviguer vers /login puis retour → pas de multiplication des appels console |

---

### B3 — Validation B2 par l'admin (puis retour étudiant)

> Se connecter en tant qu'admin d'abord (voir BLOC C).

Après validation :

| Étape | Action | Résultat |
|---|---|---|
| 1 | Se reconnecter en tant qu'étudiant | - |
| 2 | Naviguer vers `/student/dashboard` | Dashboard complet accessible ✅ |
| 3 | Vérifier les compteurs de notifications | Affichés correctement |
| 4 | Vérifier le statut de la messagerie | "Messagerie non activée" ou "Activée" selon état |

---

### B4 — Création d'un dossier de visa

**URL :** http://localhost:4200/student/dossier

| Étape | Action | Valeur | Résultat |
|---|---|---|---|
| 1 | Cliquer "Nouveau dossier" | - | Formulaire affiché |
| 2 | Saisir pays | Italie | - |
| 3 | Cliquer "Créer" | - | Dossier DOS-2026-001 créé avec statut DRAFT ✅ |
| 4 | Vérifier l'affichage | - | 14 types de documents requis listés (dont PASSPORT) ✅ |

---

### B5 — Upload de documents

**URL :** http://localhost:4200/student/documents/[dossierId]

| Type de document | Fichier test | Taille | Résultat attendu |
|---|---|---|---|
| PASSPORT | passport_test.pdf | < 10MB | Upload OK, statut PENDING |
| BIRTH_CERTIFICATE | naissance.pdf | < 10MB | Upload OK |
| LANGUAGE_CERTIFICATE | delf_b2.pdf | < 10MB | Upload OK |
| Fichier trop grand | fichier_lourd.pdf | > 10MB | Erreur : "Fichier dépasse la taille maximale" |
| Mauvais format | image.bmp | n/a | Erreur : "Type de fichier non supporté" |

Après upload de tous les documents requis :

| Vérification | Résultat attendu |
|---|---|
| Barre de progression dans dossier.ts | 14/14 documents, 100% |
| Liste des documents manquants | "Aucun document manquant" |

---

### B6 — Soumission du dossier

**URL :** http://localhost:4200/student/dossier

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Cliquer "Soumettre le dossier" | Modal de confirmation affiché |
| 2 | Confirmer | Statut passe à SUBMITTED ✅ |
| 3 | Tenter de soumettre à nouveau | Bouton désactivé ou erreur |
| 4 | Vérifier que les documents sont toujours présents | Documents visibles ✅ (ne sont plus supprimés) |

---

### B7 — Profil étudiant

**URL :** http://localhost:4200/student/profile

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Charger la page | Données du profil chargées |
| 2 | Ne rien modifier | Bouton "Sauvegarder" grisé ✅ (hasChanges = false) |
| 3 | Modifier le téléphone | +237690000099 | Bouton "Sauvegarder" activé ✅ |
| 4 | Cliquer "Sauvegarder" | Profil mis à jour, bouton regrisé ✅ |
| 5 | Cliquer "Annuler les modifications" | Valeurs originales restaurées |

---

### B8 — Notifications étudiant

**URL :** http://localhost:4200/student/notifications

| Vérification | Résultat attendu |
|---|---|
| Chargement de la page | **Pas** de toast "Notifications chargées avec succès" ✅ |
| Présence d'une notification de soumission | "Votre dossier DOS-2026-001 a été soumis" |
| Cliquer "Marquer comme lu" | Notification grisée, compteur décrémenté |
| Cliquer "Tout marquer comme lu" | Toutes les notifications grisées |

---

### B9 — Contact Agent / Packs Premium

**URL :** http://localhost:4200/student/contact-agent/[dossierId]

| Vérification | Résultat attendu |
|---|---|
| Packs premium affichés | Oui |
| Cliquer sur un pack | Redirection vers `/student/payment/[packId]/[dossierId]` |

**URL :** http://localhost:4200/student/payment/premium-basic/1

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Sélectionner "Orange Money" | Instructions de paiement affichées (vrai numéro) |
| 2 | Cliquer "Confirmer le Paiement" | Modal "Avez-vous envoyé le reçu ?" ✅ (et non faux succès) |
| 3 | Cliquer "Oui, j'ai envoyé le reçu" | Redirection vers dashboard |
| 4 | Essayer Carte Bancaire | Méthode marquée "Bientôt disponible" (disabled) ✅ |
| 5 | Essayer IBAN | Méthode marquée "Bientôt disponible" (disabled) ✅ |

---

## BLOC C — ESPACE ADMINISTRATEUR

### Prérequis : être connecté en tant qu'admin

---

### C1 — Dashboard admin

**URL :** http://localhost:4200/admin

| Vérification | Résultat attendu |
|---|---|
| Statistiques globales affichées | Total dossiers, utilisateurs par rôle |
| Taux d'approbation calculé | 0% (aucun dossier approuvé au départ) |
| Navigation vers toutes les sections | Tous les liens fonctionnels |

---

### C2 — Création d'un agent

**URL :** http://localhost:4200/admin/create-agent

| Étape | Action | Valeur | Résultat attendu |
|---|---|---|---|
| 1 | Email | agent.marco@visapp.test | - |
| 2 | Mot de passe | Agent@2026 | - |
| 3 | Prénom / Nom | Marco / Rossi | - |
| 4 | Cliquer "Créer" | - | Modal avec **code secret en clair** affiché UNE SEULE FOIS ✅ |
| 5 | **Copier le code secret** | [noter la valeur] → `CODE_AGENT_MARCO` | **À conserver pour les tests BLOC D** |
| 6 | Fermer le modal | - | Agent visible dans la liste `/admin/agents` |

---

### C3 — Validation du certificat B2 d'un étudiant

**URL :** http://localhost:4200/admin/students

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Trouver etudiant.jean | Ligne avec statut "B2 en attente" |
| 2 | Cliquer "Valider" | Naviguer vers `/admin/validation/[userId]` |
| 3 | Télécharger le certificat | PDF B2 téléchargé ✅ |
| 4 | Remplir les notes | "Certificat DELF B2 conforme" |
| 5 | Cliquer "Valider le diplôme" | Statut passe à "Validé" ✅ |

**Test de rejet :**
| Étape | Résultat attendu |
|---|---|
| Cliquer "Rejeter" avec motif "Document illisible" | Statut passe à "Rejeté" ✅ |
| L'étudiant peut re-soumettre | Bouton "Soumettre à nouveau" visible côté étudiant |

---

### C4 — Gestion des dossiers (admin)

**URL :** http://localhost:4200/admin/dossiers

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Voir la liste des dossiers | DOS-2026-001 avec statut SUBMITTED |
| 2 | Cliquer sur le numéro de dossier | Détails chargés via endpoint dédié ✅ (pas de chargement de tous les dossiers) |
| 3 | Sur la page détail | Documents du dossier listés |
| 4 | Assigner à l'agent Marco | Statut passe à IN_REVIEW |
| 5 | Approuver le dossier | Statut APPROVED, **documents toujours visibles** ✅ |

**Test rejet :**
| Étape | Résultat attendu |
|---|---|
| Rejeter avec motif "Documents manquants" | Statut REJECTED, **documents toujours présents** ✅ |
| Tenter d'approuver un dossier DRAFT | Erreur : "statut doit être SUBMITTED ou IN_REVIEW" ✅ |

---

### C5 — Activation du garant

**URL :** http://localhost:4200/admin/guarantors

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Trouver garant.paul | Statut "Inactif" |
| 2 | Cliquer "Activer" | Statut passe à "Actif" |
| 3 | Le garant peut maintenant se connecter | Test A7 réussi ✅ |

---

### C6 — Assignation premium

**URL :** http://localhost:4200/admin/premium-assignments

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Cliquer "Nouvelle assignation" | Modal ouvert |
| 2 | Sélectionner étudiant Jean | etudiant.jean@visapp.test |
| 3 | Sélectionner agent Marco | agent.marco@visapp.test |
| 4 | Confirmer | Assignation créée, notification envoyée à l'étudiant |
| 5 | Cliquer "Terminer l'assignation" | Assignation clôturée |

---

### C7 — Liens parent-enfant (admin)

**URL :** http://localhost:4200/admin/parent-links

| Vérification | Résultat attendu |
|---|---|
| Lien entre parent.marie et etudiant.jean visible | Statut "En attente" |
| Cliquer "Vérifier" | Statut passe à "Vérifié" |

---

### C8 — Gestion des structures

**URL :** http://localhost:4200/admin/create-structure

| Étape | Action | Valeur | Résultat |
|---|---|---|---|
| 1 | Nom de la structure | Université de Rome | - |
| 2 | Description | Institut d'enseignement supérieur | - |
| 3 | Uploader une image | Logo < 5MB (JPG/PNG) | Prévisualisation affichée |
| 4 | Créer | - | Structure visible dans `/admin/structures` |
| 5 | Modifier la structure | Cliquer sur l'icône édition | Formulaire pré-rempli |

---

## BLOC D — ESPACE AGENT

### Prérequis : être connecté en tant qu'agent (avec CODE_AGENT_MARCO)

---

### D1 — Dashboard agent

**URL :** http://localhost:4200/agent

| Vérification | Résultat attendu |
|---|---|
| Statistiques affichées | Dossiers en attente, en révision, traités |
| Onglets fonctionnels | "Tableau de bord", "Dossiers", "Tous" |
| Compteurs dans la nav | Badges de notifications et messages |
| Auto-reload 30s | Console : pas de double rechargement ✅ (fuite mémoire corrigée) |

---

### D2 — Traitement d'un dossier

**URL :** http://localhost:4200/agent

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Trouver DOS-2026-001 (assigné par l'admin) | Statut IN_REVIEW |
| 2 | Cliquer "Voir les détails" | Vers `/agent/dossier/1` |
| 3 | Voir les documents | Liste des 14 documents uploadés |
| 4 | Approuver le dossier | Modal de confirmation, puis statut APPROVED ✅ |
| 5 | Documents toujours présents | ✅ (correction Phase 3) |

**Test rejet depuis l'agent :**
| Étape | Résultat attendu |
|---|---|
| Cliquer "Rejeter" | Modal de saisie du motif (et non `window.prompt`) — ⚠️ window.prompt encore présent dans agent-dossier-details (à corriger) |

---

### D3 — Destruction de la session agent

| Étape | Action | Résultat attendu |
|---|---|---|
| Naviguer vers `/agent` puis `/login` puis `/agent` | Console : intervalles ne se multiplient pas ✅ |

---

## BLOC E — ESPACE PARENT

### Prérequis : être connecté en tant que parent (parent.marie@visapp.test)

---

### E1 — Dashboard parent

**URL :** http://localhost:4200/parent/dashboard

| Vérification | Résultat attendu |
|---|---|
| Connexion depuis /login | Redirection vers `/parent/dashboard` ✅ (et non vers `/`) |
| Statistiques | Enfants liés : 1 (Jean Dupont) |
| Dossiers de l'enfant | DOS-2026-001 visible |

---

### E2 — Gestion des enfants

**URL :** http://localhost:4200/parent/children

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Voir les liens existants | Jean Dupont — Statut "Vérifié" (après validation admin) |
| 2 | Cliquer "Voir les dossiers" | Redirection vers `/parent/dossiers?childId=1` ✅ (et non route cassée) |
| 3 | Cliquer "Voir les détails" | Redirection vers `/parent/dossiers?childId=1` ✅ |

---

### E3 — Lier un nouvel enfant

**URL :** http://localhost:4200/parent/children/link

| Étape | Action | Valeur | Résultat attendu |
|---|---|---|---|
| 1 | Email de l'enfant | etudiant.minor@visapp.test (si créé) | - |
| 2 | Type de relation | Père/Mère | - |
| 3 | Message | "Je suis le père de cet étudiant" | - |
| 4 | Envoyer la demande | - | Confirmation de soumission |

---

### E4 — Notifications parent

**URL :** http://localhost:4200/parent/notifications

| Vérification | Résultat attendu |
|---|---|
| Notifications visibles | Mises à jour du dossier de l'enfant |

---

## BLOC F — ESPACE GARANT

### Prérequis : garant activé par l'admin, connecté en tant que garant.paul@visapp.test

---

### F1 — Dashboard garant

**URL :** http://localhost:4200/guarantor/dashboard

| Vérification | Résultat attendu |
|---|---|
| Connexion depuis /login | Redirection vers `/guarantor/dashboard` ✅ |
| Assignations visibles | Liste des étudiants assignés |

---

### F2 — Accepter/Refuser une assignation

**URL :** http://localhost:4200/guarantor/assignments

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Voir l'assignation de Jean Dupont | Statut PENDING |
| 2 | Cliquer "Accepter" | Statut ACCEPTED, notification envoyée à l'étudiant |
| 3 | Cliquer "Contacter l'étudiant" | Redirection vers `/messaging/new` |

---

### F3 — Profil garant

**URL :** http://localhost:4200/guarantor/profile

| Vérification | Résultat attendu |
|---|---|
| Données du profil affichées | Organisation, Poste, Expérience |
| Modifier l'organisation | "Cabinet Martin & Associés" → Sauvegarder → succès |

---

## BLOC G — MESSAGERIE

### G1 — Activation de la messagerie (étudiant)

**URL :** http://localhost:4200/student/dashboard

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Cliquer "Activer la messagerie" | Modal de saisie du code d'activation |
| 2 | L'admin génère un code | Depuis `/admin/students` → "Générer code messagerie" |
| 3 | Saisir le code | Code généré par l'admin | Messagerie activée ✅ |

---

### G2 — Créer une conversation (étudiant → agent)

**URL :** http://localhost:4200/messaging/new

| Étape | Action | Valeur | Résultat attendu |
|---|---|---|---|
| 1 | Choisir destinataire | Marco Rossi (agent) | - |
| 2 | Sujet | "Question sur mon dossier DOS-2026-001" | - |
| 3 | Message | "Bonjour, pouvez-vous vérifier mon passeport ?" | - |
| 4 | Envoyer | - | Conversation créée, visible dans `/messaging` |

---

### G3 — Répondre à une conversation (agent)

**URL :** http://localhost:4200/messaging/[conversationId] (connecté en tant qu'agent)

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Ouvrir la conversation | Messages de l'étudiant visibles |
| 2 | Taper une réponse | "Bonjour Jean, votre passeport est bien reçu." | - |
| 3 | Envoyer | Message ajouté, scroll auto vers le bas ✅ |
| 4 | Marquer comme lu | Badge de l'étudiant mis à jour |

---

### G4 — Archiver une conversation

**URL :** http://localhost:4200/messaging

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | Cliquer l'icône archive | Modal de confirmation |
| 2 | Confirmer | Conversation disparaît de la liste active |

---

## BLOC H — NOTIFICATIONS

### H1 — Test des types de notifications

Après avoir effectué les actions suivantes, vérifier les notifications correspondantes :

| Action réalisée | Notification attendue | Destinataire |
|---|---|---|
| Soumission dossier | "Dossier DOS-2026-001 soumis" | Étudiant |
| Assignation agent premium | "Un agent premium vous a été assigné" | Étudiant |
| Approbation dossier | "Votre dossier a été approuvé" | Étudiant |
| Rejet dossier | "Votre dossier a été rejeté : [motif]" | Étudiant |
| Validation B2 | "Votre diplôme B2 a été validé" | Étudiant |

---

### H2 — Compteur de notifications non lues

**URL :** http://localhost:4200/student/notifications

| Vérification | Résultat attendu |
|---|---|
| Badge dans la nav affiche le bon nombre | Ex: "3" si 3 non lues |
| Cliquer "Tout marquer comme lu" | Badge passe à 0 |
| Pas de toast "Notifications chargées" | ✅ (corrigé Phase 3) |

---

## BLOC I — PAIEMENT (INTERFACE)

### I1 — Page de paiement

**URL :** http://localhost:4200/student/payment/premium-basic/1

| Test | Résultat attendu |
|---|---|
| Orange Money disponible | Méthode sélectionnable, instructions avec vrai numéro |
| Stripe marqué "Bientôt disponible" | Méthode grisée, non sélectionnable ✅ |
| IBAN marqué "Bientôt disponible" | Méthode grisée ✅ |
| Confirmer Orange Money | Modal "Avez-vous envoyé le reçu ?" (pas de faux succès) ✅ |
| Cliquer "Non, pas encore" | Rester sur la page de paiement |
| Cliquer "Oui, j'ai envoyé le reçu" | Redirection vers dashboard |

---

## BLOC J — PAGES PUBLIQUES

### J1 — Page d'accueil

**URL :** http://localhost:4200

| Vérification | Résultat attendu |
|---|---|
| Sections affichées | Hero, Services, Statistiques, Témoignages, Footer |
| Bouton "Commencer" | Redirection vers `/register` |
| Footer : liens légaux | Privacy Policy, Legal Notice, Terms of Use |

---

### J2 — Page 404

**URL :** http://localhost:4200/page-qui-nexiste-pas

| Vérification | Résultat attendu |
|---|---|
| Code 404 affiché | "404" en grand ✅ |
| Message | "Page introuvable" |
| Bouton "Retour à l'accueil" | Redirection vers `/` ✅ |
| Bouton "Page précédente" | `window.history.back()` ✅ |

---

### J3 — Pages légales

| URL | Contenu attendu |
|---|---|
| `/privacy-policy` | Politique de confidentialité |
| `/legal-notice` | Mentions légales |
| `/terms-of-use` | Conditions d'utilisation |
| `/features` | Présentation des fonctionnalités |
| `/contact` | Formulaire de contact |
| `/university-admission` | Informations admissions |

---

## BLOC K — SÉCURITÉ (TESTS DES CORRECTIONS PHASE 1)

### K1 — Mot de passe jamais dans l'URL

| Test | Comment vérifier | Résultat attendu |
|---|---|---|
| Flow inscription complet | Ouvrir DevTools → Réseau → observer toutes les URLs | Aucune URL ne contient `password=` ✅ |
| Historique du navigateur | Appuyer sur Retour après inscription | Aucun mot de passe visible dans l'URL ✅ |

---

### K2 — Endpoint debug supprimé

```bash
curl -H "Authorization: Bearer [TOKEN_ADMIN]" \
  http://localhost:8087/api/student/onboarding/admin/debug/user
```
**Résultat attendu :** HTTP 404 — endpoint supprimé ✅

---

### K3 — Protection `/api/student/**`

```bash
curl http://localhost:8087/api/student/onboarding/status
```
**Résultat attendu :** HTTP 401 — authentification requise ✅

---

### K4 — Code secret agent haché en DB

```sql
-- Vérifier que le secretCode en base commence par "$2a$" (BCrypt)
SELECT id, email, LEFT(secret_code, 10) AS secret_preview
FROM users
WHERE JSON_CONTAINS(roles, '"ROLE_AGENT"', '$');
```
**Résultat attendu :** `secret_preview` = `$2a$10$...` (haché BCrypt) ✅

---

### K5 — NoSuchElementException → 404

```bash
curl -H "Authorization: Bearer [TOKEN_ADMIN]" \
  http://localhost:8087/api/admin/dossiers/99999
```
**Résultat attendu :** HTTP 404 avec `{"error":"Ressource non trouvée"}` ✅ (et non 500)

---

### K6 — IllegalArgumentException → 400

```bash
curl -X POST http://localhost:8087/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test","password":"x","roles":["ROLE_ADMIN"]}'
```
**Résultat attendu :** HTTP 400 — "La création de comptes ADMIN ou AGENT n'est pas autorisée" ✅

---

## BLOC L — RÉGRESSION GÉNÉRALE

### L1 — Checklist de navigation (tester chaque lien)

| Route | Guard | Accès correct |
|---|---|---|
| `/admin` sans être admin | AdminGuard | Redirection vers `/login` ✅ |
| `/student/dashboard` sans être étudiant | StudentGuard | Redirection vers `/login` ✅ |
| `/agent` sans être agent | AgentGuard | Redirection vers `/login` ✅ |
| `/parent/dashboard` sans être parent | ParentGuard | Redirection vers `/login` ✅ |
| `/guarantor/dashboard` sans être garant | GuarantorGuard | Redirection vers `/login` ✅ |
| `/messaging` sans être connecté | AuthGuard | Redirection vers `/login` ✅ |

---

### L2 — Test lazy loading

| Vérification | Méthode | Résultat attendu |
|---|---|---|
| Bundle initial réduit | DevTools → Réseau → Filtrer JS | `main.js` < avant (sans tous les composants) |
| Chunk pour /admin | Naviguer vers `/admin` | Un fichier chunk chargé dynamiquement |
| Chunk pour /agent | Naviguer vers `/agent` | Un autre chunk |

---

### L3 — Test des types de documents (cohérence)

**URL :** http://localhost:4200/student/dossier ET http://localhost:4200/student/documents/1

| Vérification | Page dossier | Page documents | Cohérence |
|---|---|---|---|
| PASSPORT | ✅ Présent | ✅ Présent | ✅ |
| VISA_SUPPORTING_DOC | ✅ Présent | ✅ Présent | ✅ |
| Nombre total de types | 14 | 14 | ✅ |

---

### L4 — Test isMinor (étudiant né après 2008)

1. Créer un compte étudiant `etudiant.minor@visapp.test` avec `birthDate: 2010-01-15`
2. Valider son B2
3. Appeler l'API :

```bash
curl -H "Authorization: Bearer [TOKEN_ETUDIANT_MINEUR]" \
  http://localhost:8087/api/students/minor-status
```
**Résultat attendu :** `{"isMinor": true}` ✅

Pour un étudiant né en 1998 :
**Résultat attendu :** `{"isMinor": false}` ✅

---

### L5 — CORS (test depuis le frontend)

| Vérification | Résultat attendu |
|---|---|
| Frontend sur port 4200 appelle backend 8087 | Pas d'erreur CORS ✅ |
| Tentative depuis http://localhost:5000 (autre port) | Erreur CORS bloquée ✅ |

---

## DONNÉES DE RÉFÉRENCE

### Types de documents (14 types)

| Code | Nom français |
|---|---|
| PASSPORT | Passeport valide (15 mois + 2 photocopies) |
| BIRTH_CERTIFICATE | Acte de naissance légalisé au Minrex |
| LANGUAGE_CERTIFICATE | Certificat de langue B2 Italien ou Anglais |
| ADMISSION_RIEPILOGO | Lettre de préinscription universitaire (Universitaly) |
| HEALTH_INSURANCE | Assurance santé (plafond minimum 30 000 €) |
| ACCOMMODATION_PROOF | Déclaration d'hébergement en Italie (alloggio) |
| BANK_STATEMENTS | Justificatifs de capacité économique |
| DIPLOMA | BAC et relevé de notes légalisés au Minrex |
| ACADEMIC_TRANSCRIPT | Relevés de notes académiques |
| FINANCIAL_PROOF | Justificatifs financiers et preuves de ressources |
| RESIDENCE_PROOF | Justificatif de domicile en Italie |
| MEDICAL_CERTIFICATE | Certificat médical et attestations de santé |
| CRIMINAL_RECORD | Casier judiciaire et attestations de bonne conduite |
| VISA_SUPPORTING_DOC | Autres documents de support visa |

### Statuts de dossier (workflow)

```
DRAFT → SUBMITTED → IN_REVIEW → APPROVED
                              → REJECTED → (renouvellement possible)
```

### Rôles disponibles

| Rôle | Accès |
|---|---|
| ROLE_ETUDIANT | Espace étudiant, dossiers propres, messagerie |
| ROLE_PARENT | Espace parent, suivi dossiers enfants |
| ROLE_GARANT | Espace garant, assignations |
| ROLE_AGENT | Espace agent, traitement dossiers assignés |
| ROLE_ADMIN | Accès complet |
| ROLE_STRUCTURE | Accès limité (interface structure) |

### Endpoints API clés (pour Postman/curl)

```
Base URL : http://localhost:8087/api

AUTH
  POST /auth/register/student     Inscription étudiant
  POST /auth/register/parent      Inscription parent
  POST /auth/register/guarantor   Inscription garant
  POST /auth/login                Connexion standard
  POST /auth/login/agent          Connexion agent (+ code secret)
  GET  /auth/info-profile         Profil connecté

DOSSIERS (JWT requis)
  POST /dossiers                  Créer un dossier
  GET  /dossiers                  Mes dossiers
  GET  /dossiers/{id}             Détail dossier
  POST /dossiers/{id}/submit      Soumettre
  GET  /dossiers/{id}/progress    Progression
  GET  /dossiers/{id}/missing-documents  Docs manquants

DOCUMENTS (JWT requis)
  POST /documents/{dossierId}     Upload (multipart/form-data)
  GET  /documents/{id}/download   Télécharger
  DELETE /documents/{id}          Supprimer

ADMIN (JWT + ROLE_ADMIN requis)
  GET  /admin/statistics          Statistiques globales
  GET  /admin/dossiers            Tous les dossiers
  GET  /admin/dossiers/{id}       Dossier par ID ← NOUVEAU
  POST /admin/agents              Créer agent (retourne code en clair UNE FOIS)
  GET  /admin/students            Liste étudiants

NOTIFICATIONS (JWT requis)
  GET  /notifications             Mes notifications
  GET  /notifications/unread-count Compteur non lus
  PATCH /notifications/{id}/read  Marquer lu
  PATCH /notifications/mark-all-read Tout marquer lu

MESSAGERIE (JWT requis)
  POST /messaging/conversations   Nouvelle conversation
  GET  /messaging/conversations   Mes conversations
  POST /messaging/conversations/{id}/messages  Envoyer message

RÉFÉRENCE (public)
  GET  /reference/countries       Pays
  GET  /reference/institution-types  Types institutions
  GET  /reference/education-levels   Niveaux études
```

---

## ORDRE RECOMMANDÉ DES TESTS

```
1. Démarrer backend + frontend
2. Créer le compte admin (DB directement)
3. BLOC C2 : Créer l'agent → noter CODE_AGENT_MARCO
4. BLOC A1 : Inscrire l'étudiant Jean
5. BLOC A2 : Inscrire le parent Marie (avec email de Jean)
6. BLOC A3 : Inscrire le garant Paul
7. BLOC C5 : Activer le garant Paul
8. BLOC A4 : Connexion étudiant → onboarding (B1)
9. BLOC C3 : Admin valide le B2 de Jean
10. BLOC B4-B6 : Créer dossier + uploader documents + soumettre
11. BLOC D2 : Agent approuve le dossier
12. BLOC C6 : Admin assigne premium
13. BLOC G1-G3 : Messagerie étudiant ↔ agent
14. BLOC H1-H2 : Vérifier les notifications
15. BLOC K1-K6 : Tests de sécurité
16. BLOC L1-L5 : Tests de régression
```

---

*Guide de test généré le 13 mai 2026 — VisApp Famiglia v1.0-post-audit*
