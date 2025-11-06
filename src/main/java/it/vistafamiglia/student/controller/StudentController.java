package it.vistafamiglia.student.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.student.dto.StudentDashboardDto;
import it.vistafamiglia.student.dto.StudentProfileDto;
import it.vistafamiglia.student.dto.WelcomeMessageDto;
import it.vistafamiglia.student.mapper.StudentProfileMapper;
import it.vistafamiglia.student.service.DashboardService;
import it.vistafamiglia.student.service.StudentService;
import it.vistafamiglia.student.service.WelcomeService;
import it.vistafamiglia.messaging.service.MessagingActivationService;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Contrôleur REST pour la gestion des profils étudiants.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux étudiants de gérer leur profil,
 * vérifier leur statut mineur, obtenir des messages d'accueil personnalisés et
 * accéder à leur tableau de bord.</p>
 *
 * <p>Les endpoints sont sécurisés et nécessitent une authentification JWT valide.
 * L'utilisateur connecté doit avoir le rôle STUDENT.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */

@RestController
@RequestMapping("/api/students/")
@RequiredArgsConstructor
@Tag(name = "Student Profile", description = "Endpoints pour la gestion des profils étudiants")
public class StudentController {

    /** Service de gestion des profils étudiants */
    private final StudentService studentService;

    /** Mapper pour convertir entre entités et DTOs */
    private final StudentProfileMapper mapper;

    /** Service de génération des messages d'accueil */
    private final WelcomeService welcomeService;

    /** Service de gestion du tableau de bord étudiant */
    private final DashboardService dashboardService;

    /** Service pour l'activation de la messagerie */
    private final MessagingActivationService messagingActivationService;

    /**
     * Récupère le profil étudiant de l'utilisateur connecté.
     *
     * <p>Cet endpoint retourne les informations du profil étudiant associé à l'utilisateur
     * authentifié. Si aucun profil n'existe, une réponse 404 est retournée.</p>
     *
     * @param user L'utilisateur authentifié (injecté automatiquement par Spring Security)
     * @return ResponseEntity contenant le profil étudiant ou 404 si non trouvé
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Profil étudiant", description = "Récupère le profil étudiant de l'utilisateur connecté")
    public ResponseEntity<StudentProfileDto> getProfile(@AuthenticationPrincipal User user) {
        System.out.println("=== DEBUG STUDENT PROFILE ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("User Email: " + user.getEmail());
        System.out.println("User Roles: " + user.getRoles());
        System.out.println("User FirstName: " + user.getFirstName());
        System.out.println("User LastName: " + user.getLastName());
        System.out.println("==============================");
        
        var profile = studentService.getByUser(user);
        if (profile == null) {
            // Si le profil n'existe pas, le créer automatiquement
            System.out.println("Profil étudiant non trouvé, création automatique...");
            profile = studentService.createMinimalProfile(user);
        } else {
            System.out.println("Profil étudiant trouvé: " + profile.getFirstName() + " " + profile.getLastName());
        }
        return ResponseEntity.ok(mapper.toDto(profile));
    }

    /**
     * Vérifie si l'étudiant est mineur et retourne les recommandations appropriées.
     *
     * <p>Cet endpoint analyse la date de naissance de l'étudiant pour déterminer
     * s'il est mineur (< 18 ans) et retourne des recommandations spécifiques
     * pour son accompagnement.</p>
     *
     * @param user L'utilisateur authentifié
     * @return ResponseEntity contenant le statut mineur et les recommandations
     */
    @GetMapping("/minor-status")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Vérification du statut mineur", description = "Vérifie si l'étudiant est mineur et retourne les recommandations")
    public ResponseEntity<StudentService.MinorStatusResponse> checkMinorStatus(@AuthenticationPrincipal User user) {
        System.out.println("=== DEBUG MINOR STATUS ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("User Email: " + user.getEmail());
        System.out.println("User Roles: " + user.getRoles());
        System.out.println("==========================");
        
        var response = studentService.checkMinorStatus(user);
        return ResponseEntity.ok(response);
    }

    /**
     * Génère un message d'accueil personnalisé et animé pour l'étudiant.
     *
     * <p>Cet endpoint génère un message d'accueil personnalisé basé sur la langue
     * préférée de l'utilisateur, avec une animation aléatoire et une invitation
     * pour les parents.</p>
     *
     * @param user L'utilisateur authentifié
     * @return ResponseEntity contenant le message d'accueil personnalisé
     */
    @GetMapping("/welcome")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Message d'accueil personnalisé", description = "Génère un message d'accueil animé personnalisé pour l'étudiant")
    public ResponseEntity<WelcomeMessageDto> getWelcomeMessage (@AuthenticationPrincipal User user) {
        System.out.println("=== DEBUG WELCOME MESSAGE ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("User Email: " + user.getEmail());
        System.out.println("User Roles: " + user.getRoles());
        System.out.println("=============================");
        
        var message = welcomeService.generateWelcomeMessage(user);
        return ResponseEntity.ok(message);
    }

    /**
     * Génère un message d'accueil spécial pour les étudiants mineurs.
     *
     * <p>Cet endpoint génère un message d'accueil adapté aux étudiants mineurs,
     * avec des informations spécifiques sur l'accompagnement requis.</p>
     *
     * @param /user L'utilisateur authentifié
     * @return ResponseEntity contenant le message d'accueil pour mineur
     */
    @GetMapping("/welcome/minor")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Message d'accueil pour mineur", description = "Génère un message d'accueil spécial pour les étudiants mineurs")
    public ResponseEntity<WelcomeMessageDto> getMinorWelcomeMessage(@AuthenticationPrincipal User user) {
        var message = welcomeService.generateMinorWelcomeMessage(user);
        return ResponseEntity.ok(message);
    }

    /**
     * Récupère le tableau de bord complet de l'étudiant.
     *
     * <p>Cet endpoint retourne toutes les informations nécessaires pour le tableau
     * de bord étudiant : profil, statut mineur, dossier de visa, admission,
     * certificats, documents, liens parents, garants et posts récents du forum.</p>
     *
     * @param user L'utilisateur authentifié
     * @return ResponseEntity contenant le tableau de bord complet
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Tableau de bord étudiant", description = "Récupère le tableau de bord complet avec toutes les informations")
    public ResponseEntity<StudentDashboardDto> getDashboard (@AuthenticationPrincipal User user) {
        var dashboard = dashboardService.getDashboard(user);
        return ResponseEntity.ok(dashboard);
    }


    /**
     * Met à jour le profil de l'étudiant connecté.
     */
    @PatchMapping("/profile")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Mettre à jour mon profil étudiant", description = "Met à jour les champs fournis du profil étudiant de l'utilisateur connecté")
    public ResponseEntity<StudentProfileDto> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody it.vistafamiglia.student.dto.UpdateStudentProfileRequest req) {
        var updated = studentService.updateProfile(user, req);
        return ResponseEntity.ok(mapper.toDto(updated));
    }

    /**
     * Supprime le profil étudiant de l'utilisateur connecté.
     */
    /**
     *
     * @param user
     * @return
    */

    @DeleteMapping("profile")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Supprimer le profil étudiant", description = "Supprime le profil etudiant de l'utilisateur connecté (idempotant)")
    public ResponseEntity<Void> deleteProfile(@AuthenticationPrincipal User user) {
        studentService.deleteProfile(user);
        return  ResponseEntity.noContent().build();
    }

    /**
     * Requête partielle pour mise à jour du profil étudiant.
     */

    /**
     * Vérifie le statut d'activation de la messagerie pour l'étudiant connecté
     */
    @GetMapping("/messaging-status")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Statut de la messagerie", description = "Vérifie si la messagerie est activée pour l'étudiant")
    public ResponseEntity<Map<String, Object>> getMessagingStatus(@AuthenticationPrincipal User user) {
        try {
            Map<String, Object> status = messagingActivationService.getMessagingStatus(user.getId());
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "error", "Erreur lors de la vérification du statut",
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Valide et active le code d'activation de la messagerie
     */
    @PostMapping("/messaging-activate")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Activer la messagerie", description = "Valide le code d'activation et active la messagerie pour l'étudiant")
    public ResponseEntity<Map<String, Object>> activateMessaging(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> request) {
        try {
            String activationCode = request.get("activationCode");
            if (activationCode == null || activationCode.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Code d'activation requis",
                    "message", "Veuillez fournir un code d'activation"
                ));
            }
            
            messagingActivationService.validateAndActivateCode(activationCode.trim(), user);
            
            return ResponseEntity.ok(Map.of(
                "message", "Messagerie activée avec succès",
                "success", true
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Code d'activation invalide",
                "message", e.getMessage(),
                "success", false
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "error", "Erreur lors de l'activation",
                "message", e.getMessage(),
                "success", false
            ));
        }
    }
}


