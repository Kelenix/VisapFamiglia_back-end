package it.vistafamiglia.admin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.admin.service.AdminService;
import it.vistafamiglia.auth.dto.AgentCreationRequest;
import it.vistafamiglia.auth.dto.AgentCreationResponse;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.messaging.entity.MessagingActivationCode;
import it.vistafamiglia.messaging.service.MessagingActivationService;
import it.vistafamiglia.notification.entity.PremiumAssignment;
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.service.NotificationService;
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

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Dashboard", description = "API pour la gestion du tableau de bord administrateur")
public class AdminController {

    private final AdminService adminService;
    private final StudentProfileMapper studentProfileMapper;
    private final UserService userService;
    private final NotificationService notificationService;
    private final MessagingActivationService messagingActivationService;

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les statistiques globales", description = "Retourne les statistiques agrégées de tous les dossiers et utilisateurs")
    public ResponseEntity<Map<String, Object>> getGlobalStatistics() {
        return ResponseEntity.ok(adminService.getGlobalStatistics());
    }

    @GetMapping("/statistics/dossiers")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les statistiques des dossiers", description = "Retourne les statistiques des dossiers par statut")
    public ResponseEntity<Map<String, Long>> getDossierStatistics() {
        Map<String, Object> globalStats = adminService.getGlobalStatistics();
        return ResponseEntity.ok((Map<String, Long>) globalStats.get("dossiers"));
    }

    @GetMapping("/statistics/users")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les statistiques des utilisateurs", description = "Retourne les statistiques des utilisateurs par rôle")
    public ResponseEntity<Map<String, Long>> getUserStatistics() {
        Map<String, Object> globalStats = adminService.getGlobalStatistics();
        return ResponseEntity.ok((Map<String, Long>) globalStats.get("users"));
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AGENT')")
    @Operation(summary = "Obtenir tous les étudiants", description = "Retourne la liste de tous les utilisateurs avec le rôle étudiant")
    public ResponseEntity<List<User>> getAllStudents() {
        try {
            List<User> students = adminService.getAllStudents();
            return ResponseEntity.ok(students != null ? students : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of()); // Retourner une liste vide plutôt qu'une erreur
        }
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les détails d'un étudiant", description = "Retourne les détails d'un étudiant spécifique")
    public ResponseEntity<User> getStudentDetails(@PathVariable Long studentId) {
        try {
            User student = adminService.getStudentDetails(studentId);
            return ResponseEntity.ok(student);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la récupération de l'étudiant " + studentId + ": " + e.getMessage() + " ===");
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/students/onboarding")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir tous les étudiants avec statut d'onboarding", description = "Retourne la liste de tous les étudiants avec leur statut d'onboarding")
    public ResponseEntity<List<Map<String, Object>>> getAllStudentsWithOnboardingStatus() {
        return ResponseEntity.ok(adminService.getAllStudentsWithOnboardingStatus());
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
                    .secretCode(agent.getSecretCode())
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

    @PostMapping("/dossiers/{dossierId}/assign/{agentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Assigner un dossier à un agent", description = "Assigne un dossier spécifique à un agent pour traitement")
    public ResponseEntity<VisaDossier> assignDossierToAgent(@PathVariable Long dossierId, @PathVariable Long agentId) {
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
    public ResponseEntity<VisaDossier> reviewDossier(@PathVariable Long dossierId) {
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
    public ResponseEntity<VisaDossier> approveDossier(@PathVariable Long dossierId) {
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
    public ResponseEntity<VisaDossier> rejectDossier(@PathVariable Long dossierId, @RequestBody Map<String, String> request) {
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

    @GetMapping("/agents/{agentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Obtenir les détails d'un agent", description = "Retourne les détails d'un agent spécifique")
    public ResponseEntity<User> getAgentDetails(@PathVariable Long agentId) {
        return ResponseEntity.ok(adminService.getAgentDetails(agentId));
    }

    @PutMapping("/agents/{agentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Modifier un agent", description = "Met à jour les informations d'un agent")
    public ResponseEntity<Map<String, String>> updateAgent(@PathVariable Long agentId, @RequestBody Map<String, String> updateData) {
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
    public ResponseEntity<Map<String, String>> deleteAgent(@PathVariable Long agentId) {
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
    public ResponseEntity<Map<String, String>> deleteDossier(@PathVariable Long dossierId, @AuthenticationPrincipal User admin) {
        try {
            System.out.println("=== DEBUG: Tentative de suppression du dossier " + dossierId + " par l'admin " + admin.getEmail() + " ===");
            System.out.println("=== DEBUG: Rôles de l'admin: " + admin.getRoles() + " ===");
            
            // Vérification supplémentaire du rôle admin
            if (!admin.getRoles().contains(it.vistafamiglia.user.entity.RoleName.ROLE_ADMIN)) {
                System.out.println("=== DEBUG: L'utilisateur n'a pas le rôle ADMIN ===");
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
            
            System.out.println("=== DEBUG: Dossier " + dossierId + " supprimé avec succès par l'admin ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la suppression du dossier " + dossierId + ": " + e.getMessage() + " ===");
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
            System.out.println("=== DEBUG: Tentative d'assignation premium par l'admin " + admin.getEmail() + " ===");
            
            Long studentId = Long.valueOf(request.get("studentId").toString());
            Long agentId = Long.valueOf(request.get("agentId").toString());
            String assignmentReason = request.getOrDefault("assignmentReason", "Assignation premium par l'administrateur").toString();
            String adminNotes = request.getOrDefault("adminNotes", "").toString();
            
            PremiumAssignment assignment = notificationService.assignPremiumStudent(
                studentId, agentId, assignmentReason, adminNotes);
            
            Map<String, Object> response = Map.of(
                "message", "Étudiant premium assigné avec succès",
                "assignment", assignment,
                "success", true
            );
            
            System.out.println("=== DEBUG: Assignation premium créée avec l'ID " + assignment.getId() + " ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de l'assignation premium: " + e.getMessage() + " ===");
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
            System.out.println("=== DEBUG: Récupération des étudiants premium par l'admin " + admin.getEmail() + " ===");
            List<Map<String, Object>> premiumStudents = adminService.getPremiumStudents();
            System.out.println("=== DEBUG: " + premiumStudents.size() + " étudiants premium trouvés ===");
            return ResponseEntity.ok(premiumStudents != null ? premiumStudents : List.of());
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la récupération des étudiants premium: " + e.getMessage() + " ===");
            e.printStackTrace();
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
            System.out.println("=== DEBUG: Récupération de toutes les assignations premium par l'admin " + admin.getEmail() + " ===");
            List<PremiumAssignment> assignments = notificationService.getAllActiveAssignments();
            System.out.println("=== DEBUG: " + assignments.size() + " assignations actives trouvées ===");
            
            // Utiliser un Set pour garantir l'unicité basée sur l'ID avant la conversion
            java.util.Set<Long> seenIds = new java.util.HashSet<>();
            
            // Convertir les entités en Maps pour éviter les problèmes de sérialisation JSON
            List<Map<String, Object>> assignmentsList = assignments.stream()
                .filter(assignment -> {
                    // Filtrer les doublons basés sur l'ID
                    Long id = assignment.getId();
                    if (seenIds.contains(id)) {
                        System.out.println("=== DEBUG: Doublon détecté et ignoré - ID: " + id + " ===");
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
            
            System.out.println("=== DEBUG: " + assignmentsList.size() + " assignations uniques retournées ===");
            return ResponseEntity.ok(assignmentsList);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la récupération des assignations: " + e.getMessage() + " ===");
            e.printStackTrace();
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
            @PathVariable Long assignmentId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal User admin) {
        try {
            System.out.println("=== DEBUG: Fin d'assignation " + assignmentId + " par l'admin " + admin.getEmail() + " ===");
            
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
            
            System.out.println("=== DEBUG: Assignation " + assignmentId + " terminée avec succès ===");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la fin d'assignation: " + e.getMessage() + " ===");
            e.printStackTrace();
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
            @PathVariable Long studentId,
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
    public ResponseEntity<User> getParentDetails(@PathVariable Long parentId) {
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
    public ResponseEntity<Map<String, String>> updateParent(@PathVariable Long parentId, @RequestBody Map<String, String> updateData) {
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
    public ResponseEntity<Map<String, String>> deleteParent(@PathVariable Long parentId) {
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
    public ResponseEntity<Map<String, Object>> activateGuarantor(@PathVariable Long guarantorId, @AuthenticationPrincipal User admin) {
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
}
