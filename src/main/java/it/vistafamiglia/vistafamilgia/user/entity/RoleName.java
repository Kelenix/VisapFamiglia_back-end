package it.vistafamiglia.vistafamilgia.user.entity;

/**
 * Énumération des rôles utilisateur dans le système
 *
 * Cette énumération définit tous les rôles possibles qu'un utilisateur
 * peut avoir dans l'application. Un utilisateur peut avoir plusieurs
 * rôles simultanément pour accéder à différentes fonctionnalités.
 *
 * Hiérarchie des rôles (du moins au plus privilégié) :
 * - ROLE_ETUDIANT : Utilisateur principal, initie les demandes de visa
 * - ROLE_PARENT : Responsable légal, suit le dossier de l'étudiant
 * - ROLE_GARANT : Accompagnateur, soutient l'étudiant dans sa démarche
 * - ROLE_AGENT : Personnel institutionnel, traite les dossiers
 * - ROLE_STRUCTURE : Institution partenaire, gère ses propres agents
 * - ROLE_ADMIN : Administrateur système, accès complet
 *
 * Conventions de nommage :
 * - Préfixe "ROLE_" requis par Spring Security
 * - Noms en majuscules pour la cohérence avec les standards
 * - Correspondance avec les fonctionnalités métier
 *
 * Utilisation :
 * - Dans les annotations @PreAuthorize
 * - Dans la configuration de sécurité
 * - Pour l'attribution des permissions
 * - Dans la logique métier d'autorisation
 */

public enum RoleName {

    /**
     * Rôle étudiant - Utilisateur principal du système
     *
     * Permissions :
     * - Créer et gérer son dossier de visa
     * - Uploader ses documents
     * - Suivre l'état de sa demande
     * - Communiquer avec l'institution
     * - Accéder à son tableau de bord
     */
    ROLE_ETUDIANT,
    ROLE_PARENT,
    ROLE_GARANT,
    ROLE_AGENT,
    ROLE_STRUCTURE,
    ROLE_ADMIN
}
