package it.vistafamiglia.admin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.admin.service.AdminService;
import it.vistafamiglia.admin.service.DossierExportService;
import it.vistafamiglia.auth.dto.AgentCreationRequest;
import it.vistafamiglia.auth.dto.AgentCreationResponse;
import it.vistafamiglia.auth.dto.AdminCreationRequest;
import it.vistafamiglia.auth.dto.AdminCreationResponse;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.guarent.entity.GuarantAssignment;
import it.vistafamiglia.guarent.entity.AssignmentStatus;
import it.vistafamiglia.guarent.repository.GuarantAssignmentRepository;
import it.vistafamiglia.messaging.entity.MessagingActivationCode;
import it.vistafamiglia.messaging.service.MessagingActivationService;
import it.vistafamiglia.notification.entity.PremiumAssignment;
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.user.entity.RoleName;
import lombok.extern.slf4j.Slf4j;
import it.vistafamiglia.student.entity.StudentProfile;
import it.vistafamiglia.student.mapper.StudentProfileMapper;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Dashboard", description = "API pour la gestion du tableau de bord administrateur")
public class AdminController {

    private final AdminService adminService;
    private final StudentProfileMapper studentProfileMapper;
    private final UserService userService;
    private final NotificationService notificationService;
    private final MessagingActivationService messagingActivationService;
    private final VisaDossierRepository visaDossierRepository;
    private final GuarantAssignmentRepository guarantAssignmentRepository;
    private final DossierService dossierService;
    private final DossierExportService dossierExportService;
    private final UserRepository userRepository;

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les statistiques globales", description = "Retourne les statistiques agrégées de tous les dossiers et utilisateurs")
    public ResponseEntity<Map<String, Object>> getGlobalStatistics() {
        return ResponseEntity.ok(adminService.getGlobalStatistics());
    }

    @GetMapping("/statistics/dossiers")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les statistiques des dossiers", description = "Retourne les statistiques des dossiers par statut")
    public ResponseEntity<it.vistafamiglia.admin.dto.DossierStatisticsDto> getDossierStatistics() {
        return ResponseEntity.ok(adminService.getDossierStatistics());
    }

    @GetMapping("/statistics/users")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les statistiques des utilisateurs", description = "Retourne les statistiques des utilisateurs par rôle")
    public ResponseEntity<it.vistafamiglia.admin.dto.UserStatisticsDto> getUserStatistics() {
        return ResponseEntity.ok(adminService.getUserStatistics());
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AGENT')")
    @Operation(summary = "Obtenir tous les étudiants",
               description = "Retourne la liste des étudiants. Paramètre optionnel 'search' pour filtrer côté serveur par prénom, nom ou email.")
    public ResponseEntity<List<User>> getAllStudents(
            @RequestParam(value = "search", required = false) String search) {
        try {
            // Rétrocompatible : sans 'search', retourne tous les étudiants comme avant
            List<User> students = (search == null || search.isBlank())
                    ? adminService.getAllStudents()
                    : adminService.searchStudents(search);
            return ResponseEntity.ok(students != null ? students : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of()); // Retourner une liste vide plutôt qu'une erreur
        }
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les détails d'un étudiant", description = "Retourne les détails d'un étudiant spécifique")
    public ResponseEntity<User> getStudentDetails(@PathVariable UUID studentId) {
        try {
            User student = adminService.getStudentDetails(studentId);
            return ResponseEntity.ok(student);
        } catch (Exception e) {
            log.debug("Erreur lors de la récupération de l'étudiant {}: {}", studentId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/students/onboarding")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir tous les étudiants avec statut d'onboarding",
               description = "Retourne la liste des étudiants avec onboarding. Paramètre optionnel 'search' pour filtrer côté serveur (prénom, nom, email).")
    public ResponseEntity<List<Map<String, Object>>> getAllStudentsWithOnboardingStatus(
            @RequestParam(value = "search", required = false) String search) {
        return ResponseEntity.ok(adminService.getAllStudentsWithOnboardingStatus(search));
    }

    @GetMapping("/students/profiles")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir tous les profils étudiants", description = "Retourne la liste de tous les profils étudiants")
    public ResponseEntity<List<StudentProfile>> getAllStudentProfiles() {
        return ResponseEntity.ok(adminService.getAllStudentProfiles());
    }

    @GetMapping("/dossiers")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir tous les dossiers", description = "Retourne la liste de tous les dossiers de visa")
    public ResponseEntity<List<VisaDossier>> getAllDossiers() {
        return ResponseEntity.ok(adminService.getAllDossiers());
    }

    @GetMapping("/dossiers/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir un dossier par ID", description = "Retourne les détails d'un dossier spécifique")
    public ResponseEntity<VisaDossier> getDossierById(@PathVariable UUID id) {
        return adminService.getDossierById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/dossiers/status/{status}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les dossiers par statut", description = "Retourne la liste des dossiers avec un statut spécifique")
    public ResponseEntity<List<VisaDossier>> getDossiersByStatus(@PathVariable DossierStatus status) {
        return ResponseEntity.ok(adminService.getDossiersByStatus(status));
    }

    @PostMapping("/agents")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Créer un compte agent", description = "Crée un nouveau compte agent avec un code secret généré automatiquement")
    public ResponseEntity<AgentCreationResponse> createAgent(@RequestBody AgentCreationRequest request) {
        try {
            User agent = userService.createAgent(request);
            
            AgentCreationResponse response = AgentCreationResponse.builder()
                    .userId(agent.getId())
                    .email(agent.getEmail())
                    .firstName(agent.getFirstName())
                    .lastName(agent.getLastName())
                    .secretCode(agent.getClearSecretCode()) // code en clair, affiché une seule fois
                    .message("Compte agent créé avec succès. Le code secret a été généré automatiquement.")
                    .build();
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                AgentCreationResponse.builder()
                    .message("Erreur: " + e.getMessage())
                    .build()
            );
        }
    }

    @PostMapping("/admins")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Créer un compte administrateur", description = "Crée un nouveau compte administrateur. Seuls les administrateurs peuvent créer d'autres administrateurs.")
    public ResponseEntity<AdminCreationResponse> createAdmin(@RequestBody AdminCreationRequest request) {
        try {
            User admin = adminService.createAdmin(
                    request.getEmail(),
                    request.getPassword(),
                    request.getFirstName(),
                    request.getLastName(),
                    request.getPhone()
            );
            
            AdminCreationResponse response = AdminCreationResponse.builder()
                    .userId(admin.getId())
                    .email(admin.getEmail())
                    .firstName(admin.getFirstName())
                    .lastName(admin.getLastName())
                    .message("Compte administrateur créé avec succès.")
                    .build();
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                AdminCreationResponse.builder()
                    .message("Erreur: " + e.getMessage())
                    .build()
            );
        }
    }

    @PostMapping("/dossiers/{dossierId}/assign/{agentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Assigner un dossier à un agent", description = "Assigne un dossier spécifique à un agent pour traitement")
    public ResponseEntity<VisaDossier> assignDossierToAgent(@PathVariable UUID dossierId, @PathVariable UUID agentId) {
        try {
            VisaDossier dossier = adminService.assignDossierToAgent(dossierId, agentId);
            return ResponseEntity.ok(dossier);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/dossiers/{dossierId}/review")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Mettre un dossier en révision", description = "Met un dossier en révision par l'administrateur")
    public ResponseEntity<VisaDossier> reviewDossier(@PathVariable UUID dossierId) {
        try {
            VisaDossier dossier = adminService.reviewDossier(dossierId);
            return ResponseEntity.ok(dossier);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/dossiers/{dossierId}/approve")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Approuver un dossier", description = "Approuve un dossier par l'administrateur")
    public ResponseEntity<VisaDossier> approveDossier(@PathVariable UUID dossierId) {
        try {
            VisaDossier dossier = adminService.approveDossier(dossierId);
            return ResponseEntity.ok(dossier);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/dossiers/{dossierId}/reject")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Rejeter un dossier", description = "Rejette un dossier avec une raison par l'administrateur")
    public ResponseEntity<VisaDossier> rejectDossier(@PathVariable UUID dossierId, @RequestBody Map<String, String> request) {
        try {
            String reason = request.get("reason");
            VisaDossier dossier = adminService.rejectDossier(dossierId, reason);
            return ResponseEntity.ok(dossier);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/user-info")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Informations utilisateur", description = "Retourne les informations de l'utilisateur connecté")
    public ResponseEntity<Map<String, Object>> getUserInfo(@AuthenticationPrincipal User admin) {
        Map<String, Object> userInfo = Map.of(
            "email", admin.getEmail(),
            "roles", admin.getRoles(),
            "isAdmin", admin.getRoles().contains(it.vistafamiglia.user.entity.RoleName.ROLE_ADMIN),
            "userId", admin.getId()
        );
        return ResponseEntity.ok(userInfo);
    }

    @GetMapping("/agents")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_ETUDIANT', 'ROLE_AGENT')")
    @Operation(summary = "Obtenir tous les agents", description = "Retourne la liste de tous les agents")
    public ResponseEntity<List<User>> getAllAgents() {
        try {
            List<User> agents = adminService.getAllAgents();
            return ResponseEntity.ok(agents != null ? agents : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of()); // Retourner une liste vide plutôt qu'une erreur
        }
    }

    @GetMapping("/admins")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir tous les administrateurs", description = "Retourne la liste de tous les administrateurs")
    public ResponseEntity<List<User>> getAllAdmins() {
        try {
            List<User> admins = adminService.getAllAdmins();
            return ResponseEntity.ok(admins != null ? admins : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of()); // Retourner une liste vide plutôt qu'une erreur
        }
    }

    @GetMapping("/agents/{agentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les détails d'un agent", description = "Retourne les détails d'un agent spécifique")
    public ResponseEntity<User> getAgentDetails(@PathVariable UUID agentId) {
        return ResponseEntity.ok(adminService.getAgentDetails(agentId));
    }

    @PutMapping("/agents/{agentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Modifier un agent", description = "Met à jour les informations d'un agent")
    public ResponseEntity<Map<String, String>> updateAgent(@PathVariable UUID agentId, @RequestBody Map<String, String> updateData) {
        try {
            adminService.updateAgent(agentId, updateData);
            Map<String, String> response = Map.of(
                "message", "Agent modifié avec succès",
                "agentId", agentId.toString()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur lors de la modification de l'agent",
                "message", e.getMessage(),
                "agentId", agentId.toString()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @DeleteMapping("/agents/{agentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Supprimer un agent", description = "Supprime un agent et toutes ses données associées")
    public ResponseEntity<Map<String, String>> deleteAgent(@PathVariable UUID agentId) {
        try {
            adminService.deleteAgent(agentId);
            Map<String, String> response = Map.of(
                "message", "Agent supprimé avec succès",
                "agentId", agentId.toString()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur lors de la suppression de l'agent",
                "message", e.getMessage(),
                "agentId", agentId.toString()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @DeleteMapping("/dossiers/{dossierId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Supprimer un dossier", description = "Supprime un dossier et tous ses documents associés (Admin uniquement)")
    public ResponseEntity<Map<String, String>> deleteDossier(@PathVariable UUID dossierId, @AuthenticationPrincipal User admin) {
        try {
            log.debug("Tentative de suppression du dossier {} par l'admin {}", dossierId, admin.getEmail());
            log.debug("Rôles de l'admin: {}", admin.getRoles());

            // Vérification supplémentaire du rôle admin
            if (!admin.getRoles().contains(it.vistafamiglia.user.entity.RoleName.ROLE_ADMIN)) {
                log.warn("L'utilisateur {} n'a pas le rôle ADMIN", admin.getEmail());
                Map<String, String> errorResponse = Map.of(
                    "error", "Accès refusé",
                    "message", "Seuls les administrateurs peuvent supprimer des dossiers",
                    "dossierId", dossierId.toString()
                );
                return ResponseEntity.status(403).body(errorResponse);
            }
            
            adminService.deleteDossier(dossierId);

            Map<String, String> response = Map.of(
                "message", "Dossier supprimé avec succès",
                "status", "DELETED",
                "dossierId", dossierId.toString()
            );

            log.debug("Dossier {} supprimé avec succès par l'admin", dossierId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du dossier {}: {}", dossierId, e.getMessage());
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur lors de la suppression du dossier",
                "message", e.getMessage(),
                "dossierId", dossierId.toString()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Assigne un étudiant premium à un agent
     */
    @PostMapping("/premium-assignments")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Assigner un étudiant premium", description = "Assigne un étudiant premium à un agent pour un suivi personnalisé")
    public ResponseEntity<Map<String, Object>> assignPremiumStudent(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal User admin) {
        try {
            log.debug("Tentative d'assignation premium par l'admin {}", admin.getEmail());
            
            UUID studentId = UUID.fromString(request.get("studentId").toString());
            UUID agentId = UUID.fromString(request.get("agentId").toString());
            String assignmentReason = request.getOrDefault("assignmentReason", "Assignation premium par l'administrateur").toString();
            String adminNotes = request.getOrDefault("adminNotes", "").toString();

            PremiumAssignment assignment = notificationService.assignPremiumStudent(
                studentId, agentId, assignmentReason, adminNotes);
            
            Map<String, Object> response = Map.of(
                "message", "Étudiant premium assigné avec succès",
                "assignment", assignment,
                "success", true
            );
            
            log.debug("Assignation premium créée avec l'ID {}", assignment.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de l'assignation premium: {}", e.getMessage());
            Map<String, Object> errorResponse = Map.of(
                "error", "Erreur lors de l'assignation premium",
                "message", e.getMessage(),
                "success", false
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Récupère tous les étudiants premium
     */
    @GetMapping("/premium-students")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Lister les étudiants premium", description = "Récupère la liste de tous les étudiants premium")
    public ResponseEntity<List<Map<String, Object>>> getPremiumStudents(@AuthenticationPrincipal User admin) {
        try {
            log.debug("Récupération des étudiants premium par l'admin {}", admin.getEmail());
            List<Map<String, Object>> premiumStudents = adminService.getPremiumStudents();
            log.debug("{} étudiants premium trouvés", premiumStudents.size());
            return ResponseEntity.ok(premiumStudents != null ? premiumStudents : List.of());
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des étudiants premium: {}", e.getMessage(), e);
            // Retourner une liste vide plutôt qu'une erreur pour éviter d'afficher un message d'erreur au frontend
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Récupère toutes les assignations premium
     */
    @GetMapping("/premium-assignments")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Lister les assignations premium", description = "Récupère toutes les assignations premium actives")
    public ResponseEntity<List<Map<String, Object>>> getPremiumAssignments(@AuthenticationPrincipal User admin) {
        try {
            log.debug("Récupération de toutes les assignations premium par l'admin {}", admin.getEmail());
            List<PremiumAssignment> assignments = notificationService.getAllActiveAssignments();
            log.debug("{} assignations actives trouvées", assignments.size());
            
            // Utiliser un Set pour garantir l'unicité basée sur l'ID avant la conversion
            java.util.Set<UUID> seenIds = new java.util.HashSet<>();

            // Convertir les entités en Maps pour éviter les problèmes de sérialisation JSON
            List<Map<String, Object>> assignmentsList = assignments.stream()
                .filter(assignment -> {
                    // Filtrer les doublons basés sur l'ID
                    UUID id = assignment.getId();
                    if (seenIds.contains(id)) {
                        log.debug("Doublon détecté et ignoré - ID: {}", id);
                        return false;
                    }
                    seenIds.add(id);
                    return true;
                })
                .map(assignment -> {
                Map<String, Object> assignmentMap = new java.util.HashMap<>();
                assignmentMap.put("id", assignment.getId());
                assignmentMap.put("status", assignment.getStatus().name());
                assignmentMap.put("assignmentReason", assignment.getAssignmentReason() != null ? assignment.getAssignmentReason() : "");
                assignmentMap.put("adminNotes", assignment.getAdminNotes() != null ? assignment.getAdminNotes() : "");
                assignmentMap.put("createdAt", assignment.getCreatedAt() != null ? assignment.getCreatedAt().toString() : null);
                assignmentMap.put("updatedAt", assignment.getUpdatedAt() != null ? assignment.getUpdatedAt().toString() : null);
                assignmentMap.put("endedAt", assignment.getEndedAt() != null ? assignment.getEndedAt().toString() : null);
                
                // Informations de l'étudiant
                if (assignment.getStudent() != null) {
                    Map<String, Object> studentMap = new java.util.HashMap<>();
                    studentMap.put("id", assignment.getStudent().getId());
                    studentMap.put("firstName", assignment.getStudent().getFirstName() != null ? assignment.getStudent().getFirstName() : "");
                    studentMap.put("lastName", assignment.getStudent().getLastName() != null ? assignment.getStudent().getLastName() : "");
                    studentMap.put("email", assignment.getStudent().getEmail() != null ? assignment.getStudent().getEmail() : "");
                    assignmentMap.put("student", studentMap);
                }
                
                // Informations de l'agent
                if (assignment.getAgent() != null) {
                    Map<String, Object> agentMap = new java.util.HashMap<>();
                    agentMap.put("id", assignment.getAgent().getId());
                    agentMap.put("firstName", assignment.getAgent().getFirstName() != null ? assignment.getAgent().getFirstName() : "");
                    agentMap.put("lastName", assignment.getAgent().getLastName() != null ? assignment.getAgent().getLastName() : "");
                    agentMap.put("email", assignment.getAgent().getEmail() != null ? assignment.getAgent().getEmail() : "");
                    assignmentMap.put("agent", agentMap);
                }
                
                return assignmentMap;
                })
                .collect(Collectors.toList());
            
            log.debug("{} assignations uniques retournées", assignmentsList.size());
            return ResponseEntity.ok(assignmentsList);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des assignations: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Termine une assignation premium
     */
    @PatchMapping("/premium-assignments/{assignmentId}/end")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Terminer une assignation", description = "Termine une assignation premium")
    public ResponseEntity<Map<String, Object>> endPremiumAssignment(
            @PathVariable UUID assignmentId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal User admin) {
        try {
            log.debug("Fin d'assignation {} par l'admin {}", assignmentId, admin.getEmail());
            
            String reason = request.getOrDefault("reason", "Assignation terminée par l'administrateur");
            PremiumAssignment assignment = notificationService.endAssignment(assignmentId, reason);
            
            // Convertir l'entité en Map pour éviter les problèmes de sérialisation JSON
            Map<String, Object> assignmentMap = new java.util.HashMap<>();
            assignmentMap.put("id", assignment.getId());
            assignmentMap.put("status", assignment.getStatus().name());
            assignmentMap.put("assignmentReason", assignment.getAssignmentReason() != null ? assignment.getAssignmentReason() : "");
            assignmentMap.put("adminNotes", assignment.getAdminNotes() != null ? assignment.getAdminNotes() : "");
            assignmentMap.put("createdAt", assignment.getCreatedAt() != null ? assignment.getCreatedAt().toString() : null);
            assignmentMap.put("updatedAt", assignment.getUpdatedAt() != null ? assignment.getUpdatedAt().toString() : null);
            assignmentMap.put("endedAt", assignment.getEndedAt() != null ? assignment.getEndedAt().toString() : null);
            
            // Informations de l'étudiant
            if (assignment.getStudent() != null) {
                Map<String, Object> studentMap = new java.util.HashMap<>();
                studentMap.put("id", assignment.getStudent().getId());
                studentMap.put("firstName", assignment.getStudent().getFirstName() != null ? assignment.getStudent().getFirstName() : "");
                studentMap.put("lastName", assignment.getStudent().getLastName() != null ? assignment.getStudent().getLastName() : "");
                studentMap.put("email", assignment.getStudent().getEmail() != null ? assignment.getStudent().getEmail() : "");
                assignmentMap.put("student", studentMap);
            }
            
            // Informations de l'agent
            if (assignment.getAgent() != null) {
                Map<String, Object> agentMap = new java.util.HashMap<>();
                agentMap.put("id", assignment.getAgent().getId());
                agentMap.put("firstName", assignment.getAgent().getFirstName() != null ? assignment.getAgent().getFirstName() : "");
                agentMap.put("lastName", assignment.getAgent().getLastName() != null ? assignment.getAgent().getLastName() : "");
                agentMap.put("email", assignment.getAgent().getEmail() != null ? assignment.getAgent().getEmail() : "");
                assignmentMap.put("agent", agentMap);
            }
            
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Assignation terminée avec succès");
            response.put("assignment", assignmentMap);
            response.put("success", true);
            
            log.debug("Assignation {} terminée avec succès", assignmentId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la fin d'assignation: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Erreur lors de la fin d'assignation");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Génère un code d'activation pour la messagerie d'un étudiant
     */
    @PostMapping("/students/{studentId}/messaging-code")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Générer un code d'activation messagerie", description = "Génère un code d'activation pour permettre à un étudiant d'accéder à la messagerie")
    public ResponseEntity<Map<String, Object>> generateMessagingActivationCode(
            @PathVariable UUID studentId,
            @AuthenticationPrincipal User admin) {
        try {
            MessagingActivationCode code = messagingActivationService.generateActivationCode(studentId, admin);
            Map<String, Object> response = Map.of(
                "message", "Code d'activation généré avec succès",
                "activationCode", code.getActivationCode(),
                "studentId", studentId,
                "createdAt", code.getCreatedAt().toString(),
                "success", true
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = Map.of(
                "error", "Erreur lors de la génération du code",
                "message", e.getMessage(),
                "success", false
            );
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = Map.of(
                "error", "Erreur inattendue",
                "message", e.getMessage(),
                "success", false
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Récupère le dernier code d'activation messagerie pour un étudiant (utilisé ou non)
     */
    @GetMapping("/students/{studentId}/messaging-code")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Récupérer le dernier code messagerie", description = "Retourne le dernier code d'activation messagerie généré pour un étudiant, qu'il ait été utilisé ou non")
    public ResponseEntity<Map<String, Object>> getMessagingCode(@PathVariable UUID studentId) {
        try {
            java.util.List<MessagingActivationCode> codes = messagingActivationService.getActivationCodesForStudent(studentId);
            Map<String, Object> response = new java.util.HashMap<>();
            if (!codes.isEmpty()) {
                MessagingActivationCode last = codes.get(0); // trié par createdAt DESC
                response.put("hasCode", true);
                response.put("activationCode", last.getActivationCode());
                response.put("used", Boolean.TRUE.equals(last.getUsed()));
                response.put("createdAt", last.getCreatedAt() != null ? last.getCreatedAt().toString() : null);
                response.put("usedAt", last.getUsedAt() != null ? last.getUsedAt().toString() : null);
            } else {
                response.put("hasCode", false);
            }
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Liste toutes les relations Parent-Enfant avec les informations complètes pour l'administration.
     */
    @GetMapping("/parent-links")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Lister toutes les relations Parent-Enfant", description = "Retourne toutes les relations avec les informations du parent et de l'enfant")
    public ResponseEntity<List<it.vistafamiglia.parent.dto.ParentLinkAdminDto>> getAllParentLinks(@AuthenticationPrincipal User admin) {
        try {
            return ResponseEntity.ok(adminService.getAllParentLinksForAdmin());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Récupère tous les parents
     */
    @GetMapping("/parents")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir tous les parents", description = "Retourne la liste de tous les utilisateurs avec le rôle parent")
    public ResponseEntity<List<User>> getAllParents() {
        try {
            List<User> parents = adminService.getAllParents();
            return ResponseEntity.ok(parents != null ? parents : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Récupère les détails d'un parent
     */
    @GetMapping("/parents/{parentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les détails d'un parent", description = "Retourne les détails d'un parent spécifique")
    public ResponseEntity<User> getParentDetails(@PathVariable UUID parentId) {
        try {
            User parent = adminService.getParentDetails(parentId);
            return ResponseEntity.ok(parent);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Crée un nouveau parent
     */
    @PostMapping("/parents")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Créer un compte parent", description = "Crée un nouveau compte parent")
    public ResponseEntity<Map<String, Object>> createParent(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("password");
            String firstName = request.get("firstName");
            String lastName = request.get("lastName");
            String phone = request.getOrDefault("phone", "");

            if (email == null || password == null || firstName == null || lastName == null) {
                Map<String, Object> errorResponse = Map.of(
                    "error", "Données manquantes",
                    "message", "Email, mot de passe, prénom et nom sont requis"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }

            User parent = adminService.createParent(email, password, firstName, lastName, phone);
            
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Parent créé avec succès");
            response.put("userId", parent.getId());
            response.put("email", parent.getEmail());
            response.put("firstName", parent.getFirstName());
            response.put("lastName", parent.getLastName());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Erreur lors de la création du parent");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Erreur inattendue");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Met à jour un parent
     */
    @PutMapping("/parents/{parentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Modifier un parent", description = "Met à jour les informations d'un parent")
    public ResponseEntity<Map<String, String>> updateParent(@PathVariable UUID parentId, @RequestBody Map<String, String> updateData) {
        try {
            adminService.updateParent(parentId, updateData);
            Map<String, String> response = Map.of(
                "message", "Parent modifié avec succès",
                "parentId", parentId.toString()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur lors de la modification du parent",
                "message", e.getMessage(),
                "parentId", parentId.toString()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur inattendue",
                "message", e.getMessage(),
                "parentId", parentId.toString()
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Supprime un parent
     */
    @DeleteMapping("/parents/{parentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Supprimer un parent", description = "Supprime un parent et toutes ses données associées")
    public ResponseEntity<Map<String, String>> deleteParent(@PathVariable UUID parentId) {
        try {
            adminService.deleteParent(parentId);
            Map<String, String> response = Map.of(
                "message", "Parent supprimé avec succès",
                "parentId", parentId.toString()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur lors de la suppression du parent",
                "message", e.getMessage(),
                "parentId", parentId.toString()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur inattendue",
                "message", e.getMessage(),
                "parentId", parentId.toString()
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Récupère tous les garants
     */
    @GetMapping("/guarantors")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir tous les garants", description = "Retourne la liste de tous les utilisateurs avec le rôle garant")
    public ResponseEntity<List<User>> getAllGuarantors() {
        try {
            List<User> guarantors = adminService.getAllGuarantors();
            return ResponseEntity.ok(guarantors != null ? guarantors : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Récupère les garants en attente d'activation
     */
    @GetMapping("/guarantors/pending")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les garants en attente d'activation", description = "Retourne la liste des garants dont le compte n'est pas encore activé")
    public ResponseEntity<List<User>> getPendingGuarantors() {
        try {
            List<User> guarantors = adminService.getPendingGuarantors();
            return ResponseEntity.ok(guarantors != null ? guarantors : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Active un compte garant
     */
    @PostMapping("/guarantors/{guarantorId}/activate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Activer un compte garant", description = "Active le compte d'un garant et envoie une notification de confirmation")
    public ResponseEntity<Map<String, Object>> activateGuarantor(@PathVariable UUID guarantorId, @AuthenticationPrincipal User admin) {
        try {
            User guarantor = adminService.activateGuarantor(guarantorId);
            
            // Créer une notification pour le garant
            try {
                notificationService.createNotification(
                    guarantor,
                    Notification.NotificationType.SYSTEM_ANNOUNCEMENT,
                    "Compte activé",
                    "Votre compte garant a été activé avec succès. Vous pouvez maintenant vous connecter à votre compte.",
                    "{\"guarantorId\":" + guarantor.getId() + ",\"activatedBy\":" + admin.getId() + "}"
                );
            } catch (Exception e) {
                log.error("Erreur lors de la création de la notification pour le garant: {}", e.getMessage(), e);
                // Ne pas bloquer l'activation si la notification échoue
            }
            
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Compte garant activé avec succès");
            response.put("guarantorId", guarantor.getId());
            response.put("email", guarantor.getEmail());
            response.put("firstName", guarantor.getFirstName());
            response.put("lastName", guarantor.getLastName());
            response.put("accountActivated", true);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Erreur lors de l'activation du garant");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Erreur inattendue");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Assigne un étudiant à un garant
     * L'assignation se fait via le dossier de l'étudiant
     */
    @PostMapping("/guarantors/assign-student")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Assigner un étudiant à un garant", description = "Assigne un étudiant à un garant pour le conseil et l'accompagnement. Le garant pourra communiquer avec l'étudiant via la messagerie, mais n'aura pas accès au dossier.")
    public ResponseEntity<Map<String, Object>> assignStudentToGuarantor(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal User admin) {
        try {
            log.info("=== DEBUG: Tentative d'assignation étudiant-garant par l'admin {} ===", admin.getEmail());

            UUID studentId = UUID.fromString(request.get("studentId").toString());
            UUID guarantorId = UUID.fromString(request.get("guarantorId").toString());

            // Vérifier que l'étudiant existe
            User student = userService.getUserById(studentId);
            if (student == null || !student.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
                throw new RuntimeException("Étudiant non trouvé ou n'est pas un étudiant");
            }

            // Vérifier que le garant existe et est activé
            User guarantor = userService.getUserById(guarantorId);
            if (guarantor == null || !guarantor.getRoles().contains(RoleName.ROLE_GARANT)) {
                throw new RuntimeException("Garant non trouvé ou n'est pas un garant");
            }
            if (guarantor.getAccountActivated() == null || !guarantor.getAccountActivated()) {
                throw new RuntimeException("Le garant n'est pas encore activé");
            }

            // Trouver ou créer un dossier pour l'étudiant
            List<VisaDossier> studentDossiers = visaDossierRepository.findByOwner(student);
            VisaDossier dossier;
            if (studentDossiers.isEmpty()) {
                // Créer un dossier par défaut pour l'étudiant
                dossier = VisaDossier.builder()
                        .owner(student)
                        .dossierStatus(DossierStatus.DRAFT)
                        .visaCountry("Unknown")
                        .build();
                dossier = visaDossierRepository.save(dossier);
                log.info("=== DEBUG: Dossier créé pour l'étudiant {} avec l'ID {} ===", student.getEmail(), dossier.getId());
            } else {
                // Utiliser le premier dossier de l'étudiant
                dossier = studentDossiers.get(0);
                log.info("=== DEBUG: Utilisation du dossier existant {} pour l'étudiant {} ===", dossier.getId(), student.getEmail());
            }

            // Vérifier qu'il n'y a pas déjà une assignation active pour ce dossier et ce garant
            List<GuarantAssignment> existingAssignments = guarantAssignmentRepository.findByDossier(dossier);
            boolean alreadyAssigned = existingAssignments.stream()
                    .anyMatch(assignment -> assignment.getGuarant().getId().equals(guarantorId) 
                            && (assignment.getStatus() == AssignmentStatus.ASSIGNED 
                            || assignment.getStatus() == AssignmentStatus.ACCEPTED));
            
            if (alreadyAssigned) {
                throw new RuntimeException("L'étudiant est déjà assigné à ce garant");
            }

            // Créer l'assignation garant-dossier
            GuarantAssignment assignment = GuarantAssignment.builder()
                    .dossier(dossier)
                    .guarant(guarantor)
                    .status(AssignmentStatus.ASSIGNED)
                    .build();
            assignment = guarantAssignmentRepository.save(assignment);

            // Créer une notification pour le garant
            try {
                notificationService.createNotification(
                    guarantor,
                    Notification.NotificationType.SYSTEM_ANNOUNCEMENT,
                    "Nouvel étudiant assigné",
                    "Un nouvel étudiant (" + student.getFirstName() + " " + student.getLastName() + ") vous a été assigné. Vous pouvez maintenant communiquer avec lui via la messagerie.",
                    "{\"assignmentId\":" + assignment.getId() + ",\"studentId\":" + student.getId() + "}"
                );
            } catch (Exception e) {
                log.error("Erreur lors de la création de la notification pour le garant: {}", e.getMessage(), e);
            }

            // Créer une notification pour l'étudiant
            try {
                notificationService.createNotification(
                    student,
                    Notification.NotificationType.SYSTEM_ANNOUNCEMENT,
                    "Garant assigné",
                    "Un garant (" + guarantor.getFirstName() + " " + guarantor.getLastName() + ") vous a été assigné. Vous pouvez maintenant communiquer avec lui via la messagerie.",
                    "{\"assignmentId\":" + assignment.getId() + ",\"guarantorId\":" + guarantor.getId() + "}"
                );
            } catch (Exception e) {
                log.error("Erreur lors de la création de la notification pour l'étudiant: {}", e.getMessage(), e);
            }

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "Étudiant assigné au garant avec succès");
            response.put("assignmentId", assignment.getId());
            response.put("studentId", student.getId());
            response.put("studentFirstName", student.getFirstName());
            response.put("studentLastName", student.getLastName());
            response.put("guarantorId", guarantor.getId());
            response.put("guarantorFirstName", guarantor.getFirstName());
            response.put("guarantorLastName", guarantor.getLastName());
            response.put("success", true);

            log.info("=== DEBUG: Assignation garant-étudiant créée avec l'ID {} ===", assignment.getId());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("=== DEBUG: Erreur lors de l'assignation garant-étudiant: {} ===", e.getMessage(), e);
            Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Erreur lors de l'assignation");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur inattendue lors de l'assignation garant-étudiant: {} ===", e.getMessage(), e);
            Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("error", "Erreur inattendue");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Récupère toutes les assignations garant-étudiant
     */
    @GetMapping("/guarantors/assignments")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Lister les assignations garant-étudiant", description = "Récupère la liste de toutes les assignations garant-étudiant actives")
    public ResponseEntity<List<Map<String, Object>>> getGuarantorAssignments(@AuthenticationPrincipal User admin) {
        try {
            List<GuarantAssignment> assignments = guarantAssignmentRepository.findAll();

            List<Map<String, Object>> assignmentsList = assignments.stream()
                    .filter(assignment -> assignment.getStatus() == AssignmentStatus.ASSIGNED 
                            || assignment.getStatus() == AssignmentStatus.ACCEPTED)
                    .map(assignment -> {
                        Map<String, Object> assignmentMap = new java.util.HashMap<>();
                        assignmentMap.put("id", assignment.getId());
                        User student = assignment.getDossier().getOwner();
                        assignmentMap.put("studentId", student.getId());
                        assignmentMap.put("studentFirstName", student.getFirstName());
                        assignmentMap.put("studentLastName", student.getLastName());
                        assignmentMap.put("studentEmail", student.getEmail());
                        assignmentMap.put("guarantorId", assignment.getGuarant().getId());
                        assignmentMap.put("guarantorFirstName", assignment.getGuarant().getFirstName());
                        assignmentMap.put("guarantorLastName", assignment.getGuarant().getLastName());
                        assignmentMap.put("guarantorEmail", assignment.getGuarant().getEmail());
                        assignmentMap.put("status", assignment.getStatus().name());
                        assignmentMap.put("assignedAt", assignment.getAssignedAt() != null ? assignment.getAssignedAt().toString() : null);
                        return assignmentMap;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(assignmentsList);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des assignations garant-étudiant", e);
            return ResponseEntity.ok(List.of());
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // CRUD ADMIN — Endpoints manquants : Étudiant, Admin, Soft-Delete
    // ──────────────────────────────────────────────────────────────────

    /** Supprime un étudiant (physique) */
    @DeleteMapping("/students/{studentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Supprimer un étudiant", description = "Supprime définitivement un compte étudiant")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable UUID studentId) {
        try {
            userService.deleteUser(studentId);
            return ResponseEntity.ok(Map.of("message", "Étudiant supprimé avec succès", "studentId", studentId.toString()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Supprime un admin (physique — protégé) */
    @DeleteMapping("/admins/{adminId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Supprimer un administrateur")
    public ResponseEntity<Map<String, String>> deleteAdmin(@PathVariable UUID adminId, @AuthenticationPrincipal User currentAdmin) {
        if (currentAdmin.getId().equals(adminId)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vous ne pouvez pas supprimer votre propre compte admin"));
        }
        try {
            userService.deleteUser(adminId);
            return ResponseEntity.ok(Map.of("message", "Administrateur supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Soft-delete d'un utilisateur (préserve les statistiques) */
    @PostMapping("/users/{userId}/soft-delete")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Suppression logique", description = "Désactive le compte sans supprimer les données")
    public ResponseEntity<Map<String, String>> softDeleteUser(@PathVariable UUID userId, @RequestBody(required = false) Map<String, String> body) {
        try {
            String reason = body != null ? body.get("reason") : null;
            userService.softDeleteUser(userId, reason);
            return ResponseEntity.ok(Map.of("message", "Compte désactivé (soft delete)", "userId", userId.toString()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Restauration d'un compte soft-deleted */
    @PostMapping("/users/{userId}/restore")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Restaurer un compte supprimé")
    public ResponseEntity<Map<String, String>> restoreUser(@PathVariable UUID userId) {
        try {
            userService.restoreUser(userId);
            return ResponseEntity.ok(Map.of("message", "Compte restauré avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Statistiques incluant les comptes supprimés */
    @GetMapping("/statistics/users/detailed")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Statistiques détaillées utilisateurs (actifs + supprimés)")
    public ResponseEntity<Map<String, Object>> getDetailedUserStats() {
        return ResponseEntity.ok(adminService.getDetailedUserStatistics());
    }

    /**
     * Supprime un garant
     */
    @DeleteMapping("/guarantors/{guarantorId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Supprimer un garant", description = "Supprime un garant et toutes ses données associées")
    public ResponseEntity<Map<String, String>> deleteGuarantor(@PathVariable UUID guarantorId) {
        try {
            adminService.deleteGuarantor(guarantorId);
            Map<String, String> response = Map.of(
                "message", "Garant supprimé avec succès",
                "guarantorId", guarantorId.toString()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur lors de la suppression du garant",
                "message", e.getMessage(),
                "guarantorId", guarantorId.toString()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = Map.of(
                "error", "Erreur inattendue",
                "message", e.getMessage(),
                "guarantorId", guarantorId.toString()
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ──────────────────────────────────────────────────────────────────
    // FM-07 — Archivage des dossiers
    // ──────────────────────────────────────────────────────────────────

    @GetMapping("/dossiers/archived")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Dossiers archivés")
    public ResponseEntity<List<Map<String, Object>>> getArchivedDossiers() {
        List<VisaDossier> archived = dossierService.getArchivedDossiers();
        List<Map<String, Object>> result = archived.stream().map(d -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", d.getId());
            m.put("dossierNumber", d.getDossierNumber());
            m.put("status", d.getDossierStatus());
            m.put("visaCountry", d.getVisaCountry());
            m.put("archivedAt", d.getArchivedAt());
            m.put("owner", d.getOwner() != null ? Map.of("id", d.getOwner().getId(), "email", d.getOwner().getEmail(), "firstName", d.getOwner().getFirstName(), "lastName", d.getOwner().getLastName()) : null);
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dossiers/{id}/archive")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Archiver manuellement un dossier")
    public ResponseEntity<Map<String, String>> archiveDossier(@PathVariable UUID id) {
        dossierService.archiveDossier(id);
        return ResponseEntity.ok(Map.of("message", "Dossier archivé avec succès"));
    }

    @PostMapping("/dossiers/{id}/restore")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Restaurer un dossier archivé")
    public ResponseEntity<Map<String, String>> restoreArchivedDossier(@PathVariable UUID id) {
        dossierService.restoreDossier(id);
        return ResponseEntity.ok(Map.of("message", "Dossier restauré avec succès"));
    }

    // ──────────────────────────────────────────────────────────────────
    // FM-02 — Statistiques détaillées
    // ──────────────────────────────────────────────────────────────────

    @GetMapping("/stats/by-country")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Statistiques dossiers par pays")
    public ResponseEntity<List<Map<String, Object>>> statsByCountry() {
        List<Object[]> rows = visaDossierRepository.countByCountryNative();
        List<Map<String, Object>> result = rows.stream().map(r -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("country", r[0]);
            m.put("count", ((Number) r[1]).longValue());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/stats/by-month")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Volume mensuel des dossiers (12 derniers mois)")
    public ResponseEntity<List<Map<String, Object>>> statsByMonth() {
        java.time.Instant since = java.time.Instant.now().minus(365, ChronoUnit.DAYS);
        List<Object[]> rows = visaDossierRepository.countByMonthNative(since);
        List<Map<String, Object>> result = rows.stream().map(r -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("month", r[0]);
            m.put("count", ((Number) r[1]).longValue());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/stats/agents")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Performance des agents")
    public ResponseEntity<List<Map<String, Object>>> statsAgents() {
        List<it.vistafamiglia.user.entity.User> agents = userRepository.findActiveByRole(it.vistafamiglia.user.entity.RoleName.ROLE_AGENT);
        List<Map<String, Object>> result = agents.stream().map(agent -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("agentId", agent.getId());
            m.put("agentName", agent.getFirstName() + " " + agent.getLastName());
            m.put("agentEmail", agent.getEmail());
            m.put("totalDossiers", visaDossierRepository.countByAssignedAgent(agent));
            m.put("approvedDossiers", visaDossierRepository.countByAssignedAgentAndDossierStatus(agent, DossierStatus.APPROVED));
            m.put("inReviewDossiers", visaDossierRepository.countByAssignedAgentAndDossierStatus(agent, DossierStatus.IN_REVIEW));
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    // ──────────────────────────────────────────────────────────────────
    // FM-03 — Export Excel/CSV
    // ──────────────────────────────────────────────────────────────────

    @GetMapping("/dossiers/export")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_AGENT')")
    @Operation(summary = "Exporter les dossiers (excel ou csv)")
    public ResponseEntity<byte[]> exportDossiers(
            @RequestParam(defaultValue = "excel") String format,
            @RequestParam(required = false) String status) throws java.io.IOException {

        List<VisaDossier> dossiers;
        if (status != null && !status.isBlank()) {
            try { dossiers = dossierService.getByStatus(status); }
            catch (Exception e) { dossiers = dossierService.getAll(); }
        } else {
            dossiers = dossierService.getAll();
        }

        if ("csv".equalsIgnoreCase(format)) {
            String csv = dossierExportService.exportToCsv(dossiers);
            return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"dossiers.csv\"")
                .header("Content-Type", "text/csv; charset=UTF-8")
                .body(csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } else {
            byte[] excel = dossierExportService.exportToExcel(dossiers);
            return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"dossiers.xlsx\"")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(excel);
        }
    }
}
