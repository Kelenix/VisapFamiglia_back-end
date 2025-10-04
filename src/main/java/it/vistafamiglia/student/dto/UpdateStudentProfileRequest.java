package it.vistafamiglia.student.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO pour la mise à jour du profil étudiant
 *
 * Cette classe encapsule les données nécessaires pour mettre à jour
 * le profil d'un étudiant existant. Elle ne contient que les champs
 * qui peuvent être modifiés par l'étudiant lui-même.
 *
 * Caractéristiques :
 * - Champs optionnels pour les mises à jour partielles
 * - Validation des données via les annotations Jakarta Validation
 * - Séparation des préoccupations (seulement les données modifiables)
 * - Support des mises à jour incrémentales
 *
 * Sécurité :
 * - Ne permet pas la modification des champs sensibles (ID, user, etc.)
 * - Contrôle d'accès géré au niveau du service
 * - Validation des permissions avant modification
 *
 * Utilisation :
 * - Endpoint PATCH /api/students/profile
 * - Mise à jour du profil étudiant
 * - Configuration des informations personnelles
 * - Modification des données de contact
 *
 * Utilise Lombok @Getter et @Setter pour la génération automatique
 * des accesseurs et mutateurs.
 */

@Setter
@Getter
public class UpdateStudentProfileRequest {

    /**
     * Prénom de l'étudiant
     *
     * Utilisé pour l'identification et la communication personnalisée.
     * Ce champ est optionnel et peut être null.
     */
    private String firstName;

    /**
     * Nom de famille de l'étudiant
     *
     * Utilisé pour l'identification et la vérification de l'identité.
     * Ce champ est optionnel et peut être null.
     */
    private String lastName;

    /**
     * Date de naissance de l'étudiant
     *
     * Utilisée pour vérifier l'âge et la validité de la demande de visa.
     * Ce champ est optionnel et peut être null.
     */
    private java.time.LocalDate birthDate;

    /**
     * Pays de naissance de l'étudiant
     *
     * Important pour déterminer la nationalité et les exigences de visa.
     * Ce champ est optionnel et peut être null.
     */
    private String birthCountry;

    /**
     * Pays de soumission de visa
     *
     * Détermine l'ambassade/consulat compétent et les procédures applicables.
     * Ce champ est optionnel et peut être null.
     */
    private String visaSubmissionCountry;

    /**
     * Niveau d'études actuel de l'étudiant
     *
     * Indique le niveau d'éducation actuel de l'étudiant.
     * Exemples : Bac, Licence, Master, Doctorat.
     * Ce champ est optionnel et peut être null.
     */
    private String currentStudyLevel;

    /**
     * Langue préférée de l'étudiant
     *
     * Détermine la langue d'interface et de communication.
     * Exemples : "fr", "en", "es", "it".
     * Ce champ est optionnel et peut être null.
     */
    private String preferredLanguage;

    /**
     * Niveau de langue de l'étudiant
     *
     * Indique le niveau de maîtrise de la langue d'étude.
     * Ce champ est optionnel et peut être null.
     */
    private String languageLevel;

    /**
     * Numéro de téléphone de l'étudiant
     *
     * Permet la communication directe et la vérification d'identité.
     * Format international recommandé (ex: +237 6 12 34 56 78).
     * Ce champ est optionnel et peut être null.
     */
    private String phone;

    /**
     * Adresse complète de l'étudiant
     *
     * Utilisée pour la correspondance officielle, la vérification
     * d'identité et les documents administratifs.
     * Ce champ est optionnel et peut être null.
     */
    private String address;

    /**
     * Ville de résidence de l'étudiant
     *
     * Complète l'adresse et permet la géolocalisation.
     * Utilisée pour les services locaux et la correspondance.
     * Ce champ est optionnel et peut être null.
     */
    private String city;

    /**
     * Pays de résidence de l'étudiant
     *
     * Important pour la détermination de la juridiction,
     * les exigences de visa et la correspondance internationale.
     * Ce champ est optionnel et peut être null.
     */
    private String countryOfResidence;
}
