package it.vistafamiglia.student.service;

// import it.vistafamiglia.notification.service.EmailService; // Désactivé temporairement
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.repository.NotificationRepository;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.student.entity.StudentOnboarding;
import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.student.repository.StudentOnboardingRepository;
import it.vistafamiglia.student.repository.StudentProfileRepository;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Service pour la gestion du processus d'onboarding des étudiants
 *
 * <p>Ce service gère la logique métier du processus d'onboarding,
 * en particulier la validation du diplôme de langue B2 qui est requis
 * pour accéder au tableau de bord complet.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentOnboardingService {

    private final StudentOnboardingRepository onboardingRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    // private final EmailService emailService; // Désactivé temporairement

    /**
     * Initialise le processus d'onboarding pour un nouvel étudiant
     *
     * @param user L'utilisateur étudiant
     * @return Le processus d'onboarding créé
     */
    public StudentOnboarding initializeOnboarding(User user) {
        log.info("Initialisation du processus d'onboarding pour l'utilisateur: {}", user.getEmail());

        StudentOnboarding onboarding = StudentOnboarding.builder()
                .user(user)
                .currentStep(StudentOnboarding.OnboardingStep.ACCOUNT_CREATED)
                .b2CertificateProvided(false)
                .b2CertificateValidated(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return onboardingRepository.save(onboarding);
    }

    /**
     * Soumet un diplôme de langue B2 pour validation
     *
     * @param userId L'ID de l'utilisateur
     * @param filename Le nom du fichier du diplôme
     * @param certificateType Le type de certificat (TOEFL, IELTS, etc.)
     * @param score Le score obtenu (optionnel)
     * @return Le processus d'onboarding mis à jour
     */
    public StudentOnboarding submitB2Certificate(UUID userId, String filename, String certificateType, String score) {
        log.info("Soumission du diplôme B2 pour l'utilisateur: {}", userId);

        StudentOnboarding onboarding = getOnboardingByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Processus d'onboarding non trouvé"));

        // Mettre à jour le processus d'onboarding avec les détails
        onboarding.markB2CertificateProvided(certificateType, score, filename);
        onboarding = onboardingRepository.save(onboarding);

        // Mettre à jour le profil étudiant
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profil étudiant non trouvé"));

        profile.setB2CertificateProvided(true);
        profile.setB2CertificateFilename(filename);
        profile.setB2CertificateType(certificateType);
        if (score != null && !score.isEmpty()) {
            profile.setB2CertificateScore(score);
        }
        profile.setLanguageLevel("B2");

        studentProfileRepository.save(profile);

        log.info("Diplôme B2 soumis avec succès pour l'utilisateur: {}", userId);
        return onboarding;
    }

    /**
     * Valide un diplôme de langue B2 (action administrative)
     *
     * @param userId L'ID de l'utilisateur
     * @param validationNotes Notes de validation
     * @return Le processus d'onboarding mis à jour
     */
    public StudentOnboarding validateB2Certificate(UUID userId, String validationNotes) {
        log.info("Validation du diplôme B2 pour l'utilisateur: {}", userId);

        StudentOnboarding onboarding = getOnboardingByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Processus d'onboarding non trouvé"));

        // Mettre à jour le processus d'onboarding
        onboarding.markB2CertificateValidated(validationNotes);
        onboarding = onboardingRepository.save(onboarding);

        // Mettre à jour le profil étudiant
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profil étudiant non trouvé"));

        profile.setB2CertificateValidated(true);
        studentProfileRepository.save(profile);

        // Créer une notification pour l'étudiant
        // Utilisation de NotificationService avec REQUIRES_NEW pour isoler la transaction
        try {
            User student = profile.getUser();
            notificationService.createNotification(
                student,
                Notification.NotificationType.CERTIFICATE_VALIDATED,
                "Certificat B2 Validé",
                "Félicitations ! Votre certificat B2 a été validé avec succès. Vous pouvez maintenant accéder à toutes les fonctionnalités de la plateforme.",
                "{\"userId\": " + userId + ", \"validationNotes\": \"" + validationNotes + "\"}"
            );
        } catch (Exception e) {
            // Les erreurs de notification ne doivent pas affecter la validation du certificat
            log.error("Erreur lors de la création de la notification pour l'utilisateur: {}", userId, e);
        }

        // Envoyer l'e-mail de confirmation (désactivé temporairement)
        log.info("E-mail de confirmation B2 désactivé pour l'utilisateur: {}", userId);
        /*
        try {
            String studentName = profile.getFirstName() + " " + profile.getLastName();
            String studentEmail = profile.getUser().getEmail();
            
            log.info("Envoi de l'e-mail de confirmation B2 à: {}", studentEmail);
            emailService.sendB2ValidationConfirmation(studentEmail, studentName);
            
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'e-mail de confirmation B2 pour l'utilisateur: {}", userId, e);
            // On ne fait pas échouer la validation si l'e-mail ne peut pas être envoyé
        }
        */

        log.info("Diplôme B2 validé avec succès pour l'utilisateur: {}", userId);
        return onboarding;
    }

    /**
     * Vérifie si un étudiant peut accéder au dashboard complet
     *
     * @param userId L'ID de l'utilisateur
     * @return true si l'étudiant peut accéder au dashboard complet
     */
    public boolean canAccessFullDashboard(UUID userId) {
        StudentOnboarding onboarding = getOnboardingByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Processus d'onboarding non trouvé"));

        return onboarding.canAccessFullDashboard();
    }

    /**
     * Vérifie si un étudiant est bloqué en attente du diplôme B2
     *
     * @param userId L'ID de l'utilisateur
     * @return true si l'étudiant est bloqué
     */
    public boolean isBlockedWaitingForB2Certificate(UUID userId) {
        StudentOnboarding onboarding = getOnboardingByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Processus d'onboarding non trouvé"));

        return onboarding.isBlockedWaitingForB2Certificate();
    }

    /**
     * Récupère le statut d'onboarding d'un utilisateur
     *
     * @param userId L'ID de l'utilisateur
     * @return Le statut d'onboarding
     */
    public StudentOnboarding getOnboardingStatus(UUID userId) {
        return getOnboardingByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Processus d'onboarding non trouvé"));
    }

    /**
     * Récupère le message d'état pour l'étudiant
     *
     * @param userId L'ID de l'utilisateur
     * @return Le message d'état approprié
     */
    public String getOnboardingStatusMessage(UUID userId) {
        StudentOnboarding onboarding = getOnboardingStatus(userId);

        switch (onboarding.getCurrentStep()) {
            case ACCOUNT_CREATED:
                return "Votre progression est enregistrée. Veuillez revenir lorsque vous aurez obtenu votre diplôme de langue B2 afin de continuer.";

            case LANGUAGE_CERTIFICATE_PENDING:
                if (Boolean.TRUE.equals(onboarding.getB2CertificateValidated())) {
                    return "Votre diplôme B2 a été validé. Vous pouvez maintenant continuer votre processus d'onboarding.";
                } else {
                    return "Votre diplôme B2 est en cours de validation. Vous serez notifié dès qu'il sera validé.";
                }

            case ONBOARDING_COMPLETED:
                return "Votre processus d'onboarding est terminé. Vous avez accès à toutes les fonctionnalités.";

            default:
                return "Statut d'onboarding inconnu.";
        }
    }

    /**
     * Récupère le processus d'onboarding d'un utilisateur
     *
     * @param userId L'ID de l'utilisateur
     * @return Le processus d'onboarding s'il existe
     */
    private Optional<StudentOnboarding> getOnboardingByUserId(UUID userId) {
        return onboardingRepository.findByUserId(userId);
    }

    /**
     * Récupère tous les processus d'onboarding en attente de validation B2
     *
     * @return Liste des processus en attente
     */
    @Transactional(readOnly = true)
    public java.util.List<StudentOnboarding> getPendingB2Validations() {
        return onboardingRepository.findPendingB2Validation();
    }

    /**
     * Récupère tous les processus d'onboarding bloqués
     *
     * @return Liste des processus bloqués
     */
    @Transactional(readOnly = true)
    public java.util.List<StudentOnboarding> getBlockedOnboarding() {
        return onboardingRepository.findBlockedOnboarding();
    }

    /**
     * Récupère les statistiques d'onboarding
     *
     * @return Un objet contenant les statistiques
     */
    @Transactional(readOnly = true)
    public OnboardingStats getOnboardingStats() {
        long pendingB2 = onboardingRepository.countPendingB2Validation();
        long blocked = onboardingRepository.countBlockedStudents();
        long total = onboardingRepository.count();

        return new OnboardingStats(total, blocked, pendingB2, total - blocked - pendingB2);
    }

    /**
     * Récupère tous les étudiants avec leur statut d'onboarding
     *
     * @return La liste des étudiants avec leur statut d'onboarding
     */
    @Transactional(readOnly = true)
    public java.util.List<java.util.Map<String, Object>> getAllStudentsWithOnboardingStatus() {
        java.util.List<StudentOnboarding> onboardings = onboardingRepository.findAll();
        return onboardings.stream()
                .map(onboarding -> {
                    java.util.Map<String, Object> studentInfo = new java.util.HashMap<>();
                    User user = onboarding.getUser();
                    
                    studentInfo.put("userId", user.getId());
                    studentInfo.put("email", user.getEmail());
                    studentInfo.put("firstName", user.getFirstName());
                    studentInfo.put("lastName", user.getLastName());
                    studentInfo.put("currentStep", onboarding.getCurrentStep());
                    studentInfo.put("stepDescription", onboarding.getCurrentStep().getDescription());
                    studentInfo.put("b2CertificateProvided", onboarding.getB2CertificateProvided());
                    studentInfo.put("b2CertificateValidated", onboarding.getB2CertificateValidated());
                    studentInfo.put("b2CertificateType", onboarding.getB2CertificateType());
                    studentInfo.put("b2CertificateScore", onboarding.getB2CertificateScore());
                    studentInfo.put("b2CertificateFilename", onboarding.getB2CertificateFilename());
                    studentInfo.put("submittedAt", onboarding.getB2CertificateSubmittedAt());
                    studentInfo.put("validatedAt", onboarding.getB2CertificateValidatedAt());
                    studentInfo.put("validationNotes", onboarding.getValidationNotes());
                    studentInfo.put("createdAt", onboarding.getCreatedAt());
                    studentInfo.put("updatedAt", onboarding.getUpdatedAt());
                    
                    return studentInfo;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Récupère les détails d'un étudiant spécifique
     *
     * @param userId L'ID de l'utilisateur
     * @return Les détails de l'étudiant avec son statut d'onboarding
     */
    @Transactional(readOnly = true)
    public java.util.Map<String, Object> getStudentDetails(UUID userId) {
        StudentOnboarding onboarding = getOnboardingByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Processus d'onboarding non trouvé"));
        
        User user = onboarding.getUser();
        java.util.Map<String, Object> studentDetails = new java.util.HashMap<>();
        
        studentDetails.put("userId", user.getId());
        studentDetails.put("email", user.getEmail());
        studentDetails.put("firstName", user.getFirstName());
        studentDetails.put("lastName", user.getLastName());
        // Date d'inscription : priorité user.createdAt, fallback sur la date de création de l'onboarding
        String createdAt = null;
        if (user.getCreatedAt() != null) {
            createdAt = user.getCreatedAt().toString();
        } else if (onboarding.getCreatedAt() != null) {
            createdAt = onboarding.getCreatedAt().toString();
        }
        studentDetails.put("createdAt", createdAt);
        // Statuts utilisateur
        studentDetails.put("deleted", Boolean.TRUE.equals(user.getDeleted()));
        studentDetails.put("messagingActivated", Boolean.TRUE.equals(user.getMessagingActivated()));
        studentDetails.put("currentStep", onboarding.getCurrentStep());
        studentDetails.put("stepDescription", onboarding.getCurrentStep().getDescription());
        studentDetails.put("b2CertificateProvided", onboarding.getB2CertificateProvided());
        studentDetails.put("b2CertificateValidated", onboarding.getB2CertificateValidated());
        studentDetails.put("b2CertificateType", onboarding.getB2CertificateType());
        studentDetails.put("b2CertificateScore", onboarding.getB2CertificateScore());
        studentDetails.put("b2CertificateFilename", onboarding.getB2CertificateFilename());
        studentDetails.put("submittedAt", onboarding.getB2CertificateSubmittedAt());
        studentDetails.put("validatedAt", onboarding.getB2CertificateValidatedAt());
        studentDetails.put("validationNotes", onboarding.getValidationNotes());
        studentDetails.put("updatedAt", onboarding.getUpdatedAt());

        // Phone depuis StudentProfile (seulement si contient des chiffres)
        try {
            StudentProfile sp = studentProfileRepository.findByUserId(user.getId()).orElse(null);
            String rawPhone = sp != null ? sp.getPhone() : null;
            studentDetails.put("phone", (rawPhone != null && rawPhone.matches(".*\\d.*")) ? rawPhone : null);
        } catch (Exception e) {
            studentDetails.put("phone", null);
        }

        return studentDetails;
    }

    /**
     * Rejette un diplôme de langue B2 (action administrative)
     *
     * @param userId L'ID de l'utilisateur
     * @param rejectionNotes Notes de rejet
     * @return Le processus d'onboarding mis à jour
     */
    @Transactional
    public StudentOnboarding rejectB2Certificate(UUID userId, String rejectionNotes) {
        log.info("Rejet du diplôme B2 pour l'utilisateur: {}", userId);

        StudentOnboarding onboarding = getOnboardingByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Processus d'onboarding non trouvé"));

        // Marquer le diplôme comme rejeté : remettre l'étudiant à l'étape de soumission
        onboarding.setB2CertificateProvided(false);      // ← débloque le formulaire de re-soumission
        onboarding.setB2CertificateValidated(false);
        onboarding.setB2CertificateValidatedAt(java.time.LocalDateTime.now());
        onboarding.setValidationNotes(rejectionNotes);
        onboarding.setCurrentStep(StudentOnboarding.OnboardingStep.ACCOUNT_CREATED);
        onboarding.setUpdatedAt(java.time.LocalDateTime.now());

        onboarding = onboardingRepository.save(onboarding);

        // Mettre à jour le profil étudiant
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profil étudiant non trouvé"));

        profile.setB2CertificateValidated(false);
        profile.setB2CertificateProvided(false);         // ← cohérence avec l'onboarding
        studentProfileRepository.save(profile);

        // Créer une notification pour l'étudiant
        // Utilisation de NotificationService avec REQUIRES_NEW pour isoler la transaction
        try {
            User student = profile.getUser();
            notificationService.createNotification(
                student,
                Notification.NotificationType.CERTIFICATE_REJECTED,
                "Certificat B2 Rejeté",
                "Votre certificat B2 a été rejeté. Raison: " + rejectionNotes + ". Veuillez soumettre un nouveau certificat valide.",
                "{\"userId\": " + userId + ", \"rejectionNotes\": \"" + rejectionNotes + "\"}"
            );
        } catch (Exception e) {
            // Les erreurs de notification ne doivent pas affecter le rejet du certificat
            log.error("Erreur lors de la création de la notification pour l'utilisateur: {}", userId, e);
        }

        log.info("Diplôme B2 rejeté avec succès pour l'utilisateur: {}", userId);
        return onboarding;
    }

}
