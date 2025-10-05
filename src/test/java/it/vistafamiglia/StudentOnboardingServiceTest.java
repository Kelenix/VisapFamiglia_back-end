package it.vistafamiglia;

import it.vistafamiglia.student.entity.StudentOnboarding;
import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.student.repository.StudentOnboardingRepository;
import it.vistafamiglia.student.repository.StudentProfileRepository;
import it.vistafamiglia.student.service.StudentOnboardingService;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le service d'onboarding des étudiants
 */
@ExtendWith(MockitoExtension.class)
class StudentOnboardingServiceTest {

    @Mock
    private StudentOnboardingRepository onboardingRepository;

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @InjectMocks
    private StudentOnboardingService onboardingService;

    private User testUser;
    private StudentProfile testProfile;
    private StudentOnboarding testOnboarding;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstName("Jean")
                .lastName("Dupont")
                .roles(Set.of(RoleName.ROLE_ETUDIANT))
                .build();

        testProfile = StudentProfile.builder()
                .id(1L)
                .user(testUser)
                .firstName("Jean")
                .lastName("Dupont")
                .b2CertificateProvided(false)
                .b2CertificateValidated(false)
                .build();

        testOnboarding = StudentOnboarding.builder()
                .id(1L)
                .user(testUser)
                .currentStep(StudentOnboarding.OnboardingStep.ACCOUNT_CREATED)
                .b2CertificateProvided(false)
                .b2CertificateValidated(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testInitializeOnboarding() {
        // Given
        when(onboardingRepository.save(any(StudentOnboarding.class))).thenReturn(testOnboarding);

        // When
        StudentOnboarding result = onboardingService.initializeOnboarding(testUser);

        // Then
        assertNotNull(result);
        assertEquals(StudentOnboarding.OnboardingStep.ACCOUNT_CREATED, result.getCurrentStep());
        assertEquals(testUser, result.getUser());
        assertFalse(result.getB2CertificateProvided());
        assertFalse(result.getB2CertificateValidated());

        verify(onboardingRepository).save(any(StudentOnboarding.class));
    }

    @Test
    void testSubmitB2Certificate() {
        // Given
        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));
        when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testProfile));
        when(onboardingRepository.save(any(StudentOnboarding.class))).thenReturn(testOnboarding);
        when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(testProfile);

        // When
        StudentOnboarding result = onboardingService.submitB2Certificate(
                1L, "cert.pdf", "TOEFL", "85/120"
        );

        // Then
        assertNotNull(result);
        assertTrue(result.getB2CertificateProvided());
        assertEquals(StudentOnboarding.OnboardingStep.LANGUAGE_CERTIFICATE_PENDING, result.getCurrentStep());
        assertNotNull(result.getB2CertificateSubmittedAt());

        verify(onboardingRepository).save(any(StudentOnboarding.class));
        verify(studentProfileRepository).save(any(StudentProfile.class));
    }

    @Test
    void testValidateB2Certificate() {
        // Given
        testOnboarding.setB2CertificateProvided(true);
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.LANGUAGE_CERTIFICATE_PENDING);

        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));
        when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testProfile));
        when(onboardingRepository.save(any(StudentOnboarding.class))).thenReturn(testOnboarding);
        when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(testProfile);

        // When
        StudentOnboarding result = onboardingService.validateB2Certificate(1L, "Validé");

        // Then
        assertNotNull(result);
        assertTrue(result.getB2CertificateValidated());
        assertEquals(StudentOnboarding.OnboardingStep.ONBOARDING_COMPLETED, result.getCurrentStep());
        assertEquals("Validé", result.getValidationNotes());
        assertNotNull(result.getB2CertificateValidatedAt());

        verify(onboardingRepository).save(any(StudentOnboarding.class));
        verify(studentProfileRepository).save(any(StudentProfile.class));
    }

    @Test
    void testCanAccessFullDashboard_WhenValidated() {
        // Given
        testOnboarding.setB2CertificateProvided(true);
        testOnboarding.setB2CertificateValidated(true);
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.ONBOARDING_COMPLETED);

        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));

        // When
        boolean result = onboardingService.canAccessFullDashboard(1L);

        // Then
        assertTrue(result);
    }

    @Test
    void testCanAccessFullDashboard_WhenNotValidated() {
        // Given
        testOnboarding.setB2CertificateProvided(false);
        testOnboarding.setB2CertificateValidated(false);
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.ACCOUNT_CREATED);

        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));

        // When
        boolean result = onboardingService.canAccessFullDashboard(1L);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsBlockedWaitingForB2Certificate_WhenBlocked() {
        // Given
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.ACCOUNT_CREATED);
        testOnboarding.setB2CertificateProvided(false);

        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));

        // When
        boolean result = onboardingService.isBlockedWaitingForB2Certificate(1L);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsBlockedWaitingForB2Certificate_WhenNotBlocked() {
        // Given
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.ONBOARDING_COMPLETED);
        testOnboarding.setB2CertificateProvided(true);
        testOnboarding.setB2CertificateValidated(true);

        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));

        // When
        boolean result = onboardingService.isBlockedWaitingForB2Certificate(1L);

        // Then
        assertFalse(result);
    }

    @Test
    void testGetOnboardingStatusMessage_AccountCreated() {
        // Given
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.ACCOUNT_CREATED);
        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));

        // When
        String message = onboardingService.getOnboardingStatusMessage(1L);

        // Then
        assertEquals("Votre progression est enregistrée. Veuillez revenir lorsque vous aurez obtenu votre diplôme de langue B2 afin de continuer.", message);
    }

    @Test
    void testGetOnboardingStatusMessage_PendingValidation() {
        // Given
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.LANGUAGE_CERTIFICATE_PENDING);
        testOnboarding.setB2CertificateValidated(false);
        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));

        // When
        String message = onboardingService.getOnboardingStatusMessage(1L);

        // Then
        assertEquals("Votre diplôme B2 est en cours de validation. Vous serez notifié dès qu'il sera validé.", message);
    }

    @Test
    void testGetOnboardingStatusMessage_Completed() {
        // Given
        testOnboarding.setCurrentStep(StudentOnboarding.OnboardingStep.ONBOARDING_COMPLETED);
        when(onboardingRepository.findByUserId(1L)).thenReturn(Optional.of(testOnboarding));

        // When
        String message = onboardingService.getOnboardingStatusMessage(1L);

        // Then
        assertEquals("Votre processus d'onboarding est terminé. Vous avez accès à toutes les fonctionnalités.", message);
    }
}

