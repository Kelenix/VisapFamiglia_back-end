package it.vistafamiglia.student.repository;

import it.vistafamiglia.student.entity.StudentOnboarding;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour la gestion des processus d'onboarding des étudiants
 *
 * <p>Ce repository permet de gérer les étapes d'onboarding des étudiants,
 * en particulier le suivi de la validation du diplôme de langue B2.</p>
 */

@Repository
public interface StudentOnboardingRepository extends JpaRepository<StudentOnboarding, UUID>{
    /**
     * Trouve le processus d'onboarding d'un utilisateur
     *
     * @param user L'utilisateur dont on cherche le processus d'onboarding
     * @return Le processus d'onboarding s'il existe
     */
    Optional<StudentOnboarding> findByUser(User user);

    /**
     * Trouve le processus d'onboarding d'un utilisateur par son ID
     *
     * @param userId L'ID de l'utilisateur
     * @return Le processus d'onboarding s'il existe
     */
    @Query("SELECT so FROM StudentOnboarding so WHERE so.user.id = :userId")
    Optional<StudentOnboarding> findByUserId(@Param("userId") UUID userId);

    /**
     * Trouve tous les processus d'onboarding en attente de validation B2
     *
     * @return Liste des processus en attente de validation
     */
    @Query("SELECT so FROM StudentOnboarding so WHERE so.currentStep = 'LANGUAGE_CERTIFICATE_PENDING' AND so.b2CertificateValidated = false")
    List<StudentOnboarding> findPendingB2Validation();

    /**
     * Trouve tous les processus d'onboarding bloqués (en attente du diplôme B2)
     *
     * @return Liste des processus bloqués
     */
    @Query("SELECT so FROM StudentOnboarding so WHERE so.currentStep = 'ACCOUNT_CREATED' OR (so.currentStep = 'LANGUAGE_CERTIFICATE_PENDING' AND so.b2CertificateValidated = false)")
    List<StudentOnboarding> findBlockedOnboarding();

    /**
     * Trouve tous les processus d'onboarding terminés
     *
     * @return Liste des processus terminés
     */
    @Query("SELECT so FROM StudentOnboarding so WHERE so.currentStep = 'ONBOARDING_COMPLETED' AND so.b2CertificateValidated = true")
    List<StudentOnboarding> findCompletedOnboarding();

    /**
     * Vérifie si un utilisateur a un processus d'onboarding
     *
     * @param userId L'ID de l'utilisateur
     * @return true si l'utilisateur a un processus d'onboarding
     */
    boolean existsByUserId(UUID userId);

    /**
     * Compte le nombre d'étudiants en attente de validation B2
     *
     * @return Nombre d'étudiants en attente
     */
    @Query("SELECT COUNT(so) FROM StudentOnboarding so WHERE so.currentStep = 'LANGUAGE_CERTIFICATE_PENDING' AND so.b2CertificateValidated = false")
    long countPendingB2Validation();

    /**
     * Compte le nombre d'étudiants bloqués (sans diplôme B2)
     *
     * @return Nombre d'étudiants bloqués
     */

    @Query("SELECT COUNT(so) FROM StudentOnboarding so WHERE so.currentStep = 'ACCOUNT_CREATED' OR (so.currentStep = 'LANGUAGE_CERTIFICATE_PENDING' AND so.b2CertificateValidated = false)")
    long countBlockedStudents();
}
