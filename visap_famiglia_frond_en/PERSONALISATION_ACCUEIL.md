# Personnalisation de la Page d'Accueil

## Modifications Apportées

### 1. Composant Hero (`src/app/components/hero/hero.ts`)

**Fonctionnalités ajoutées :**
- **Détection du type d'utilisateur** : Utilise `AuthService` pour déterminer le rôle de l'utilisateur connecté
- **Messages personnalisés** : Affiche un message de bienvenue adapté selon le type d'utilisateur
- **Boutons d'action contextuels** : Remplace les boutons génériques par des actions pertinentes pour chaque type d'utilisateur

### 2. Template Hero (`src/app/components/hero/hero.html`)

**Modifications :**
- Remplacement du contenu statique par des méthodes dynamiques
- Utilisation de `*ngFor` pour générer les boutons d'action
- Intégration avec le système d'authentification

## Types d'Utilisateurs Supportés

### 👨‍🎓 **Étudiant (ROLE_ETUDIANT)**
- **Message** : "Bienvenue [Prénom] ! Votre parcours vers l'Italie vous attend"
- **Description** : "Accédez à votre tableau de bord pour suivre votre dossier, uploader vos documents et communiquer avec nos agents."
- **Boutons** : 
  - "Mon Tableau de Bord" → `/student/dashboard`
  - "Mes Documents" → `/student/documents`

### 👨‍👩‍👧‍👦 **Parent (ROLE_PARENT)**
- **Message** : "Bienvenue [Prénom] ! Accompagnez votre enfant dans son projet italien"
- **Description** : "Suivez le parcours de votre enfant, consultez ses documents et restez informé de l'avancement de son dossier."
- **Boutons** : 
  - "Mes Enfants" → `/parent/children`
  - "Suivi des Dossiers" → `/parent/dossiers`

### 🏢 **Garant (ROLE_GARANT)**
- **Message** : "Bienvenue [Prénom] ! Votre soutien fait la différence"
- **Description** : "Gérez vos engagements de garantie et suivez les dossiers pour lesquels vous vous êtes porté garant."
- **Boutons** : 
  - "Mes Engagements" → `/guarantor/assignments`
  - "Mon Profil" → `/guarantor/profile`

### 🛠️ **Agent (ROLE_AGENT)**
- **Message** : "Bienvenue [Prénom] ! Gérez efficacement les dossiers étudiants"
- **Description** : "Gérez efficacement les dossiers étudiants, validez les documents et accompagnez les étudiants dans leur démarche."
- **Boutons** : 
  - "Tableau de Bord" → `/agent/dashboard`
  - "Dossiers" → `/agent/dossiers`

### 👑 **Administrateur (ROLE_ADMIN)**
- **Message** : "Bienvenue [Prénom] ! Tableau de bord administrateur"
- **Description** : "Supervisez l'ensemble de la plateforme, gérez les utilisateurs et analysez les statistiques du système."
- **Boutons** : 
  - "Administration" → `/admin/dashboard`
  - "Gestion Utilisateurs" → `/admin/users`

### 👤 **Utilisateur Non Connecté**
- **Message** : "Votre avenir en Italie commence ici" (message par défaut)
- **Description** : "Simplifiez votre processus d'immigration étudiant avec VisApp Famiglia. Nous vous guidons à chaque étape, de la recherche d'université jusqu'à l'obtention de votre visa."
- **Boutons** : 
  - "Commencer" → `/register`
  - "En savoir plus" → `/features`

## Avantages de cette Implémentation

1. **Expérience Utilisateur Améliorée** : Chaque utilisateur voit un contenu adapté à son rôle
2. **Navigation Contextuelle** : Les boutons d'action dirigent vers les fonctionnalités pertinentes
3. **Personnalisation** : Utilisation du prénom de l'utilisateur pour un accueil plus chaleureux
4. **Maintenabilité** : Code modulaire et facilement extensible pour de nouveaux rôles
5. **Performance** : Pas d'impact sur les performances, utilise les services existants

## Compatibilité

- ✅ **Rétrocompatible** : Les utilisateurs non connectés voient toujours le contenu original
- ✅ **Extensible** : Facile d'ajouter de nouveaux types d'utilisateurs
- ✅ **Responsive** : Fonctionne sur tous les appareils
- ✅ **Accessible** : Respecte les standards d'accessibilité

## Tests

Pour tester la personnalisation :
1. Connectez-vous avec différents types d'utilisateurs
2. Vérifiez que le message de bienvenue change selon le rôle
3. Vérifiez que les boutons d'action sont adaptés au rôle
4. Vérifiez que la déconnexion remet le contenu par défaut
