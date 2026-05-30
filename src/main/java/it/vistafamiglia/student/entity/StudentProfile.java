package it.vistafamiglia.student.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité représentant le profil étudiant dans le système VisApp.
 *
 * <p>Cette classe encapsule toutes les informations spécifiques à un étudiant
 * nécessaires pour le processus de demande de visa. Elle maintient une relation
 * {@code @OneToOne} avec l'entité {@link User}, garantissant qu'un utilisateur
 * ne peut avoir qu'un seul profil étudiant.</p>
 *
 * <p>Le profil étudiant contient des informations critiques comme la date de naissance,
 * le pays de naissance et le pays de soumission du visa, qui sont utilisées pour
 * déterminer l'éligibilité et les exigences spécifiques.</p>
 *
 * <p>La classe utilise Lombok pour réduire le code boilerplate et inclut une
 * méthode métier {@link #isMinor()} pour calculer dynamiquement le statut mineur.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 * @see User
 */
@Entity
@Table(name = "student_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {

    /**
     * Identifiant unique du profil étudiant.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Relation avec l'utilisateur propriétaire du profil.
     */
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Noms requis par le schéma (NOT NULL)
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    /** Date de naissance de l'étudiant. */
    private LocalDate birthDate;

    /** Pays de naissance de l'étudiant. */
    private String birthCountry;

    /** Pays où le visa sera soumis (colonne: visa_deposit_country). */
    @Column(name = "visa_deposit_country")
    private String visaSubmissionCountry;

    @Column(name = "language_level")
    private String languageLevel;

    /**
     * Indique si l'étudiant a fourni un diplôme de langue B2
     */
    @Column(name = "b2_certificate_provided")
    @Builder.Default
    private Boolean b2CertificateProvided = false;

    /**
     * Indique si le diplôme de langue B2 a été validé
     */
    @Column(name = "b2_certificate_validated")
    @Builder.Default
    private Boolean b2CertificateValidated = false;

    /**
     * Nom du fichier du diplôme B2
     */
    @Column(name = "b2_certificate_filename")
    private String b2CertificateFilename;

    /**
     * Type de certificat de langue B2 (TOEFL, IELTS, DELF, etc.)
     */
    @Column(name = "b2_certificate_type")
    private String b2CertificateType;

    /**
     * Score obtenu au certificat de langue B2
     */
    @Column(name = "b2_certificate_score")
    private String b2CertificateScore;

    /**
     * Niveau d'études actuel de l'étudiant - optionnel
     *
     * Indique le niveau d'études actuel de l'étudiant
     * Exemples : Bac, Licence, Master, Doctorat
     */
    @Column(name = "current_study_level")
    private String currentStudyLevel;

    /**
     * Langue préférée de l'étudiant - optionnel
     *
     * Détermine la langue d'interface et de communication
     * Exemples : "fr", "en", "es", "it"
     */
    @Column(name = "preferred_language")
    private String preferredLanguage;

    /**
     * Numéro de téléphone de l'étudiant - optionnel
     *
     * Permet la communication directe et la vérification d'identité
     * Format international recommandé (ex: +237 6 12 34 56 78)
     */
    @Column(name = "phone")
    private String phone;

    /**
     * Adresse complète de l'étudiant - optionnel
     *
     * Utilisée pour :
     * - La correspondance officielle
     * - La vérification d'identité
     * - Les documents administratifs
     */
    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    /**
     * Ville de résidence de l'étudiant - optionnel
     *
     * Complète l'adresse et permet la géolocalisation
     * Utilisée pour les services locaux et la correspondance
     */
    @Column(name = "city")
    private String city;

    /**
     * Pays de résidence de l'étudiant - optionnel
     *
     * Important pour :
     * - La détermination de la juridiction
     * - Les exigences de visa
     * - La correspondance internationale
     */
    @Column(name = "country_of_residence")
    private String countryOfResidence;

    public boolean isMinor() {
        if (birthDate == null) return false;
        return java.time.Period.between(birthDate, java.time.LocalDate.now()).getYears() < 18;
    }

    /**
     * Vérifie si l'étudiant peut accéder au dashboard complet
     *
     * @return true si l'étudiant a un diplôme B2 validé
     */
    public boolean canAccessFullDashboard() {
        return Boolean.TRUE.equals(b2CertificateProvided) &&
                Boolean.TRUE.equals(b2CertificateValidated);
    }

    /**
     * Vérifie si l'étudiant est bloqué en attente du diplôme B2
     *
     * @return true si l'étudiant est bloqué
     */
    public boolean isBlockedWaitingForB2Certificate() {
        return !Boolean.TRUE.equals(b2CertificateProvided) ||
                !Boolean.TRUE.equals(b2CertificateValidated);
    }
}


