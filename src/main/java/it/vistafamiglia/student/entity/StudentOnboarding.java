package it.vistafamiglia.student.entity;


import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité représentant le processus d'onboarding d'un étudiant
 *
 * <p>Cette classe gère le suivi des étapes d'onboarding des étudiants,
 * en particulier la validation du diplôme de langue B2 qui est requis
 * pour accéder au tableau de bord complet.</p>
 *
 * <p>Le système enregistre l'étape où l'étudiant s'est arrêté et bloque
 * l'accès au dashboard tant que le diplôme B2 n'est pas fourni et validé.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 */

@Entity
@Table(name = "student_onboarding", indexes = {
    @jakarta.persistence.Index(name = "idx_onboarding_user", columnList = "user_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentOnboarding {

    /**
     * Identifiant unique du processus d'onboarding
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Relation avec l'utilisateur étudiant
     */
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /**
     * Étape actuelle de l'onboarding
     *
     * Valeurs possibles :
     * - ACCOUNT_CREATED : Compte créé, en attente du diplôme B2
     * - LANGUAGE_CERTIFICATE_PENDING : Diplôme B2 en cours de validation
     * - LANGUAGE_CERTIFICATE_VALIDATED : Diplôme B2 validé, onboarding complet
     * - ONBOARDING_COMPLETED : Processus d'onboarding terminé
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", nullable = false)
    private OnboardingStep currentStep;

    /**
     * Indique si le diplôme de langue B2 a été fourni
     */
    @Column(name = "b2_certificate_provided")
    @Builder.Default
    private Boolean b2CertificateProvided = false;

    /**
     * Indique si le diplôme de langue B2 a été validé par l'administration
     */
    @Column(name = "b2_certificate_validated")
    @Builder.Default
    private Boolean b2CertificateValidated = false;

    /**
     * Date de soumission du diplôme B2
     */
    @Column(name = "b2_certificate_submitted_at")
    private LocalDateTime b2CertificateSubmittedAt;

    /**
     * Date de validation du diplôme B2
     */
    @Column(name = "b2_certificate_validated_at")
    private LocalDateTime b2CertificateValidatedAt;

    /**
     * Type de certificat de langue B2 soumis
     */
    @Column(name = "b2_certificate_type")
    private String b2CertificateType;

    /**
     * Score obtenu au certificat de langue B2
     */
    @Column(name = "b2_certificate_score")
    private String b2CertificateScore;

    /**
     * Nom du fichier du diplôme B2 soumis
     */
    @Column(name = "b2_certificate_filename")
    private String b2CertificateFilename;

    /**
     * Commentaires ou remarques sur la validation du diplôme
     */
    @Column(name = "validation_notes", columnDefinition = "TEXT")
    private String validationNotes;

    /**
     * Date de création du processus d'onboarding
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Date de dernière mise à jour
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Indique si l'étudiant peut accéder au dashboard complet
     *
     * @return true si l'étudiant a un accès complet, false sinon
     */
    public boolean canAccessFullDashboard() {
        return currentStep == OnboardingStep.ONBOARDING_COMPLETED &&
                Boolean.TRUE.equals(b2CertificateValidated);
    }

    /**
     * Indique si l'étudiant est bloqué en attente du diplôme B2
     *
     * @return true si l'étudiant est bloqué, false sinon
     */
    public boolean isBlockedWaitingForB2Certificate() {
        return currentStep == OnboardingStep.ACCOUNT_CREATED ||
                (currentStep == OnboardingStep.LANGUAGE_CERTIFICATE_PENDING &&
                        !Boolean.TRUE.equals(b2CertificateValidated));
    }

    /**
     * Met à jour l'étape d'onboarding
     *
     * @param newStep La nouvelle étape
     */
    public void updateStep(OnboardingStep newStep) {
        this.currentStep = newStep;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Marque le diplôme B2 comme fourni
     */
    public void markB2CertificateProvided() {
        this.b2CertificateProvided = true;
        this.b2CertificateSubmittedAt = LocalDateTime.now();
        this.currentStep = OnboardingStep.LANGUAGE_CERTIFICATE_PENDING;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Marque le diplôme B2 comme fourni avec les détails
     */
    public void markB2CertificateProvided(String certificateType, String score, String filename) {
        this.b2CertificateProvided = true;
        this.b2CertificateType = certificateType;
        this.b2CertificateScore = score;
        this.b2CertificateFilename = filename;
        this.b2CertificateSubmittedAt = LocalDateTime.now();
        this.currentStep = OnboardingStep.LANGUAGE_CERTIFICATE_PENDING;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Marque le diplôme B2 comme validé
     */
    public void markB2CertificateValidated(String notes) {
        this.b2CertificateValidated = true;
        this.b2CertificateValidatedAt = LocalDateTime.now();
        this.validationNotes = notes;
        this.currentStep = OnboardingStep.ONBOARDING_COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Énumération des étapes d'onboarding
     */
    public enum OnboardingStep {
        /**
         * Compte créé, en attente du diplôme B2
         */
        ACCOUNT_CREATED("Compte créé - En attente du diplôme B2"),

        /**
         * Diplôme B2 soumis, en cours de validation
         */
        LANGUAGE_CERTIFICATE_PENDING("Diplôme B2 soumis - En cours de validation"),

        /**
         * Diplôme B2 validé, onboarding complet
         */
        LANGUAGE_CERTIFICATE_VALIDATED("Diplôme B2 validé"),

        /**
         * Processus d'onboarding terminé
         */
        ONBOARDING_COMPLETED("Onboarding terminé - Accès complet");

        private final String description;

        OnboardingStep(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (currentStep == null) {
            currentStep = OnboardingStep.ACCOUNT_CREATED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
