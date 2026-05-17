package it.vistafamiglia.student.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.student.service.StudentOnboardingService;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Contrôleur pour la gestion du dashboard des étudiants
 *
 * <p>Ce contrôleur gère l'accès conditionnel au dashboard des étudiants
 * en fonction de leur statut d'onboarding et de la validation du diplôme B2.</p>
 */
@RestController
@RequestMapping("/api/v1/student/dashboard")
@RequiredArgsConstructor
@Tag(name = "Student Dashboard", description = "Gestion du dashboard des étudiants")
public class StudentDashboardController {

    private final StudentOnboardingService onboardingService;

    /**
     * Vérifie l'accès au dashboard et retourne les informations appropriées
     *
     * @param user L'utilisateur connecté
     * @return Les informations d'accès au dashboard
     */
    @GetMapping("/access-check")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Vérification d'accès au dashboard", description = "Vérifie si l'étudiant peut accéder au dashboard complet")
    public ResponseEntity<Map<String, Object>> checkDashboardAccess(@AuthenticationPrincipal User user) {
        boolean canAccess = onboardingService.canAccessFullDashboard(user.getId());
        boolean isBlocked = onboardingService.isBlockedWaitingForB2Certificate(user.getId());
        String message = onboardingService.getOnboardingStatusMessage(user.getId());

        if (isBlocked) {
            // L'étudiant est bloqué, retourner le message d'attente
            Map<String, Object> response = Map.of(
                    "canAccess", false,
                    "isBlocked", true,
                    "message", message,
                    "actionRequired", "B2_CERTIFICATE_REQUIRED",
                    "nextStep", "Soumettre votre diplôme de langue B2 pour continuer"
            );
            return ResponseEntity.ok(response);
        } else if (canAccess) {
            // L'étudiant a accès complet
            Map<String, Object> response = Map.of(
                    "canAccess", true,
                    "isBlocked", false,
                    "message", "Bienvenue sur votre dashboard ! Vous avez accès à toutes les fonctionnalités.",
                    "actionRequired", "NONE",
                    "nextStep", "Continuer avec votre processus de visa"
            );
            return ResponseEntity.ok(response);
        } else {
            // L'étudiant est en cours de validation
            Map<String, Object> response = Map.of(
                    "canAccess", false,
                    "isBlocked", false,
                    "message", message,
                    "actionRequired", "WAIT_FOR_VALIDATION",
                    "nextStep", "Votre diplôme B2 est en cours de validation"
            );
            return ResponseEntity.ok(response);
        }
    }

    /**
     * Récupère les données du dashboard (accès complet uniquement)
     *
     * @param user L'utilisateur connecté
     * @return Les données du dashboard
     */
    @GetMapping("/data")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Données du dashboard", description = "Récupère les données du dashboard (accès complet requis)")
    public ResponseEntity<Map<String, Object>> getDashboardData(@AuthenticationPrincipal User user) {
        boolean canAccess = onboardingService.canAccessFullDashboard(user.getId());

        if (!canAccess) {
            return ResponseEntity.status(403).body(Map.of(
                    "error", "Accès refusé",
                    "message", "Vous devez avoir un diplôme B2 validé pour accéder au dashboard complet",
                    "actionRequired", "B2_CERTIFICATE_REQUIRED"
            ));
        }

        // Ici vous pouvez ajouter la logique pour récupérer les vraies données du dashboard
        Map<String, Object> dashboardData = Map.of(
                "welcomeMessage", "Bienvenue sur votre dashboard !",
                "userInfo", Map.of(
                        "name", user.getFirstName() + " " + user.getLastName(),
                        "email", user.getEmail()
                ),
                "features", Map.of(
                        "dossierVisa", true,
                        "documents", true,
                        "notifications", true,
                        "profil", true
                ),
                "onboardingStatus", "COMPLETED"
        );

        return ResponseEntity.ok(dashboardData);
    }

    /**
     * Redirige vers l'étape d'onboarding appropriée
     *
     * @param user L'utilisateur connecté
     * @return Les informations de redirection
     */
    @GetMapping("/redirect")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Redirection d'onboarding", description = "Détermine vers quelle étape d'onboarding rediriger l'étudiant")
    public ResponseEntity<Map<String, Object>> getOnboardingRedirect(@AuthenticationPrincipal User user) {
        boolean canAccess = onboardingService.canAccessFullDashboard(user.getId());
        boolean isBlocked = onboardingService.isBlockedWaitingForB2Certificate(user.getId());
        String message = onboardingService.getOnboardingStatusMessage(user.getId());

        if (canAccess) {
            // L'étudiant peut accéder au dashboard complet
            return ResponseEntity.ok(Map.of(
                    "redirectTo", "DASHBOARD",
                    "message", "Accès complet au dashboard autorisé",
                    "canAccess", true
            ));
        } else if (isBlocked) {
            // L'étudiant doit soumettre son diplôme B2
            return ResponseEntity.ok(Map.of(
                    "redirectTo", "B2_CERTIFICATE_SUBMISSION",
                    "message", message,
                    "canAccess", false,
                    "actionRequired", "Soumettre votre diplôme de langue B2"
            ));
        } else {
            // L'étudiant est en cours de validation
            return ResponseEntity.ok(Map.of(
                    "redirectTo", "WAITING_VALIDATION",
                    "message", message,
                    "canAccess", false,
                    "actionRequired", "Attendre la validation de votre diplôme B2"
            ));
        }
    }
}

