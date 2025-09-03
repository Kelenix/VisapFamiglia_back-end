package it.vistafamiglia.vistafamilgia.student.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.vistafamilgia.student.dto.StudentDashboardDto;
import it.vistafamiglia.vistafamilgia.student.dto.StudentProfileDto;
import it.vistafamiglia.vistafamilgia.student.dto.WelcomeMessageDto;
import it.vistafamiglia.vistafamilgia.student.mapper.StudentProfileMapper;
import it.vistafamiglia.vistafamilgia.student.service.DashboardService;
import it.vistafamiglia.vistafamilgia.student.service.StudentService;
import it.vistafamiglia.vistafamilgia.student.service.WelcomeService;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.mapstruct.control.MappingControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @Operation(summary = "Profil étudiant", description = "Récupère le profil étudiant de l'utilisateur connecté")
    public ResponseEntity<StudentProfileDto> getProfile(@AuthenticationPrincipal User user) {
        var profile = studentService.getByUser(user);
        if (profile == null) return ResponseEntity.notFound().build();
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
    @Operation(summary = "Vérification du statut mineur", description = "Vérifie si l'étudiant est mineur et retourne les recommandations")
    public ResponseEntity<StudentService.MinorStatusResponse> checkMinorStatus(@AuthenticationPrincipal User user) {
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
    @Operation(summary = "Message d'accueil personnalisé", description = "Génère un message d'accueil animé personnalisé pour l'étudiant")
    public ResponseEntity<WelcomeMessageDto> getWelcomeMessage (@AuthenticationPrincipal User user) {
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
    @Operation(summary = "Tableau de bord étudiant", description = "Récupère le tableau de bord complet avec toutes les informations")
    public ResponseEntity<StudentDashboardDto> getDashboard (@AuthenticationPrincipal User user) {
        var dashboard = dashboardService.getDashboard(user);
        return ResponseEntity.ok(dashboard);
    }

    /**
     * Récupère la liste de tous les étudiants.
     *
     * <p>Retourne tous les profils étudiants existants sous forme de DTO.</p>
     */
    @GetMapping("/all")
    @Operation(summary = "Lister tous les étudiants", description = "Retourne tous les profils étudiants")
    public ResponseEntity<java.util.List<StudentProfileDto>> getAllStudents() {
        var profiles = studentService.getAllProfiles();
        var dtos = profiles.stream().map(mapper::toDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Met à jour le profil de l'étudiant connecté.
     */
    @PatchMapping("/profile")
    @Operation(summary = "Mettre à jour mon profil étudiant", description = "Met à jour les champs fournis du profil étudiant de l'utilisateur connecté")
    public ResponseEntity<StudentProfileDto> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateStudentProfileRequest req) {
        var updated = studentService.updateProfile(
                user,
                req.firstName(),
                req.lastName(),
                req.birthDate(),
                req.birthCountry(),
                req.visaSubmissionCountry(),
                req.currentStudyLevel(),
                req.languageLevel()
        );
        return ResponseEntity.ok(mapper.toDto(updated));
    }

    /**
     * Supprime le profil étudiant de l'utilisateur connecté.
     */
    @DeleteMapping("/profile")
    @Operation(summary = "Supprimer mon profil étudiant", description = "Supprime le profil étudiant de l'utilisateur connecté (idempotent)")
    public ResponseEntity<Void> deleteProfile(@AuthenticationPrincipal User user) {
        studentService.deleteProfile(user);
        return ResponseEntity.noContent().build();
    }

    /**
     * Requête partielle pour mise à jour du profil étudiant.
     */
    public record UpdateStudentProfileRequest(
            String firstName,
            String lastName,
            java.time.LocalDate birthDate,
            String birthCountry,
            String visaSubmissionCountry,
            String currentStudyLevel,
            String languageLevel
    ) {}

}


