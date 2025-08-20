package it.vistafamiglia.vistafamilgia.auth.dto;

import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO pour l'inscription d'un parent/tuteur dans le système
 *
 * Un parent est une personne responsable d'un étudiant qui s'inscrit dans le système.
 * Cette classe permet de créer un compte parent qui sera automatiquement lié
 * à l'étudiant correspondant via l'email de l'étudiant.
 *
 * Le parent peut :
 * - Suivre le dossier de l'étudiant
 * - Recevoir des notifications importantes
 * - Accéder aux informations de progression
 * - Communiquer avec l'institution
 *
 * Utilise Lombok @Data pour générer automatiquement getters, setters, toString, etc.
 */

@Data
public class ParentRegisterRequest {

    /**
     * Email du parent - obligatoire, format email valide
     * Sert d'identifiant unique pour la connexion et la communication
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    /**
     * Mot de passe du parent - obligatoire, minimum 6 caractères
     * Doit respecter les règles de sécurité de l'application
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String password;

    /**
     * Confirmation du mot de passe - obligatoire
     * Doit correspondre exactement au mot de passe pour validation
     */
    @NotBlank(message = "La confirmation du mot de passe est obligatoire")
    private String confirmPassword;


    /**
     * Prénom du parent - obligatoire
     * Utilisé pour l'identification et la communication personnalisée
     */
    @NotBlank(message = "Le prénom est obligatoire")
    private String firstName;

    /**
     * Nom de famille du parent - obligatoire
     * Utilisé pour l'identification et la vérification de l'identité
     */
    @NotBlank(message = "Le nom de famille est obligatoire")
    private String lastName;

    /**
     * Numéro de téléphone du parent - obligatoire
     * Permet la communication urgente et la vérification d'identité
     */
    @NotBlank(message = "Le téléphone est obligatoire")
    private String phone;

    /**
     * Relation avec l'étudiant - obligatoire
     * Définit le type de lien familial (père, mère, tuteur, etc.)
     * Important pour la validation des droits d'accès
     */
    @NotBlank(message = "La relation avec l'étudiant est obligatoire")
    private String relationshipWithStudent;

    /**
     * Email de l'étudiant - optionnel mais recommandé
     * Permet d'établir automatiquement le lien parent-étudiant
     * Si non fourni, le lien devra être créé manuellement
     */
    @Email(message = "Format d'email invalide pour l'étudiant")
    private String studentEmail;
}

