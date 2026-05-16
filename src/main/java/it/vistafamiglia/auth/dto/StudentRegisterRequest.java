package it.vistafamiglia.auth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO pour l'inscription d'un étudiant dans le système
 *
 * Cette classe permet de créer un compte étudiant complet avec toutes les informations
 * nécessaires pour le processus de visa. L'étudiant est l'utilisateur principal du système
 * qui initie la demande de visa et suit son dossier.
 *
 * L'étudiant peut :
 * - Créer et gérer son dossier de visa
 * - Uploader ses documents
 * - Suivre l'état de sa demande
 * - Communiquer avec l'institution et son garant
 * - Accéder aux informations de son dossier
 *
 * Utilise Lombok @Data pour générer automatiquement getters, setters, toString, etc.
 * et Jackson @JsonFormat pour la sérialisation de la date de naissance.
 */

@Data
public class StudentRegisterRequest {

    /**
     * Email de l'étudiant - obligatoire, format email valide
     * Sert d'identifiant unique pour la connexion et la communication
     * Important pour établir les liens avec les parents et garants
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    /**
     * Mot de passe de l'étudiant - obligatoire, minimum 6 caractères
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
     * Prénom de l'étudiant - obligatoire
     * Utilisé pour l'identification et la communication personnalisée
     */
    @NotBlank(message = "Le prénom est obligatoire")
    private String firstName;

    /**
     * Nom de famille de l'étudiant - obligatoire
     * Utilisé pour l'identification et la vérification de l'identité
     */
    @NotBlank(message = "Le nom de famille est obligatoire")
    private String lastName;

    /**
     * Date de naissance de l'étudiant - obligatoire
     * Format JSON : yyyy-MM-dd
     * Utilisée pour vérifier l'âge et la validité de la demande de visa
     */
    @NotNull(message = "La date de naissance est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    /**
     * Pays de naissance de l'étudiant - obligatoire
     * Important pour déterminer la nationalité et les exigences de visa
     */
    @NotBlank(message = "Le pays de naissance est obligatoire")
    private String birthCountry;

    /**
     * Pays de dépôt de visa - obligatoire
     * Détermine l'ambassade/consulat compétent et les procédures applicables
     */
    @NotBlank(message = "Le pays de dépôt de visa est obligatoire")
    private String visaDepositCountry;

    /**
     * Niveau d'études actuel - obligatoire
     * Permet d'évaluer le profil académique et les exigences de formation
     * Exemples : Bac, Licence, Master, Doctorat
     */
    @NotBlank(message = "Le niveau d'études actuel est obligatoire")
    private String currentStudyLevel;

    /**
     * Numéro de téléphone de l'étudiant - optionnel
     */
    private String phone;

    /**
     * Langue préférée de l'étudiant - optionnel, défaut "fr"
     * Utilisée pour la communication et l'interface utilisateur
     * Détermine la langue des notifications et documents
     */
    private String preferredLanguage = "fr";

    /**
     * Certificat de langue de l'étudiant - optionnel
     * Contient les informations sur le certificat linguistique
     * Important pour prouver le niveau de langue requis
     */
    private LanguageCertificateRequest languageCertificate;

    /**
     * Classe interne pour les informations du certificat de langue
     *
     * Cette classe encapsule les détails du certificat linguistique
     * que l'étudiant peut fournir pour justifier son niveau de langue.
     */
    @Data
    public static class LanguageCertificateRequest {
        /**
         * Nom du fichier du certificat - optionnel
         * URL ou nom du fichier uploadé
         */
        private String filename;

        /**
         * Type de certificat - optionnel
         * Exemples : TOEFL, IELTS, DELF, TCF
         */
        private String certificateType;
        /**
         * Niveau obtenu - optionnel
         * Exemples : A1, A2, B1, B2, C1, C2
         */
        private String level;
        /**
         * Score obtenu - optionnel
         * Note numérique ou pourcentage selon le type de certificat
         */
        private String score;
    }
}

