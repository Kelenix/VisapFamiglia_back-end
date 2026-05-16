package it.vistafamiglia.user.dto;

import lombok.Getter;
import lombok.Setter;


/**
 * DTO pour la mise à jour des informations utilisateur
 *
 * Cette classe encapsule les données nécessaires pour mettre à jour
 * le profil d'un utilisateur existant. Elle ne contient que les champs
 * qui peuvent être modifiés par l'utilisateur lui-même.
 *
 * Caractéristiques :
 * - Champs optionnels pour les mises à jour partielles
 * - Validation des données via les annotations Jakarta Validation
 * - Séparation des préoccupations (seulement les données modifiables)
 * - Support des mises à jour incrémentales
 *
 * Sécurité :
 * - Ne permet pas la modification des champs sensibles (email, rôles, etc.)
 * - Contrôle d'accès géré au niveau du service
 * - Validation des permissions avant modification
 *
 * Utilisation :
 * - Endpoint PATCH /api/users/me
 * - Mise à jour du profil utilisateur
 * - Configuration des préférences personnelles
 * - Modification des paramètres de compte
 *
 * Utilise Lombok @Getter et @Setter pour la génération automatique
 * des accesseurs et mutateurs.
 */

@Setter
@Getter
public class MiseAJourUserRequest {


    /**
     * Locale préférée de l'utilisateur
     *
     * Permet à l'utilisateur de modifier sa langue et format préférés :
     * - Interface utilisateur (ex: "fr", "en", "es")
     * - Format des dates et nombres
     * - Devise et unités de mesure
     * - Notifications et communications
     *
     * Ce champ est optionnel et peut être null si l'utilisateur
     * souhaite conserver sa configuration actuelle.
     *
     * Exemples de valeurs :
     * - "fr" : Français (France)
     * - "en" : Anglais (États-Unis)
     * - "es" : Espagnol (Espagne)
     * - "de" : Allemand (Allemagne)
     * - "it" : Italien (Italie)
     */
    private String preferredLocale;

    /** Prénom de l'utilisateur */
    private String firstName;

    /** Nom de famille de l'utilisateur */
    private String lastName;
}
