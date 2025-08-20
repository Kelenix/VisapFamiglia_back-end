package it.vistafamiglia.vistafamilgia.user.dto;

import it.vistafamiglia.vistafamilgia.user.entity.RoleName;

import java.util.Set;
import java.util.UUID;

/**
 * DTO (Data Transfer Object) pour la représentation des utilisateurs
 *
 * Cette classe record encapsule les informations d'un utilisateur
 * qui sont exposées via l'API. Elle exclut les informations sensibles
 * comme le mot de passe et ne contient que les données nécessaires
 * pour l'affichage et la communication avec le frontend.
 *
 * Caractéristiques :
 * - Record Java 14+ pour l'immutabilité et la concision
 * - Exclut le mot de passe pour la sécurité
 * - Inclut les informations de profil essentielles
 * - Support des rôles multiples pour l'autorisation
 * - Informations de configuration utilisateur
 *
 * Utilisation :
 * - Réponse des endpoints d'API
 * - Transfert de données vers le frontend
 * - Sérialisation JSON pour les communications
 * - Représentation des utilisateurs dans les listes
 *
 * @param id Identifiant unique de l'utilisateur
 * @param email Adresse email (identifiant de connexion)
 * @param roles Ensemble des rôles attribués
 * @param preferredLocale Langue et format préférés
 * @param premiumActive Statut des fonctionnalités premium
 * @param emailVerified Statut de vérification de l'email
 */

public record UserDto(
        /**
         * Identifiant unique de l'utilisateur
         *
         * UUID généré automatiquement lors de la création du compte.
         * Utilisé pour identifier de manière unique l'utilisateur
         * dans toutes les opérations de l'API.
         */
        UUID id,


        /**
         * Adresse email de l'utilisateur
         *
         * Sert d'identifiant de connexion et de moyen de communication.
         * Doit être unique dans le système et valide.
         */
        String email,

        /**
         * Ensemble des rôles attribués à l'utilisateur
         *
         * Détermine les permissions et accès de l'utilisateur :
         * - ROLE_ETUDIANT : Accès aux fonctionnalités étudiant
         * - ROLE_PARENT : Accès aux fonctionnalités parent
         * - ROLE_GARANT : Accès aux fonctionnalités garant
         * - ROLE_AGENT : Accès aux fonctionnalités agent
         * - ROLE_STRUCTURE : Accès aux fonctionnalités structure
         * - ROLE_ADMIN : Accès administrateur complet
         *
         * Un utilisateur peut avoir plusieurs rôles simultanément.
         */
        Set<RoleName> roles,

        /**
         * Locale préférée de l'utilisateur
         *
         * Détermine la langue et le format des données :
         * - Interface utilisateur (ex: "fr", "en", "es")
         * - Format des dates et nombres
         * - Devise et unités de mesure
         * - Notifications et communications
         *
         * Peut être null si non configuré.
         */
        String preferredLocale,

        /**
         * Statut des fonctionnalités premium
         *
         * Indique si l'utilisateur a accès aux fonctionnalités avancées :
         * - false : Compte standard (fonctionnalités de base)
         * - true : Compte premium (fonctionnalités avancées)
         *
         * Utilisé pour la différenciation des services et la monétisation.
         */
        Boolean premiumActive,

        /**
         * Statut de vérification de l'email
         *
         * Indique si l'email de l'utilisateur a été vérifié :
         * - false : Email non vérifié (compte en attente de validation)
         * - true : Email vérifié (compte pleinement actif)
         *
         * Important pour la sécurité et la confiance dans l'identité.
         */
        Boolean emailVerified
) {}


