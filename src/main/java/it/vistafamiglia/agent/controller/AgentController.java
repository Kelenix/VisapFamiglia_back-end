package it.vistafamiglia.agent.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.agent.service.AgentService;
import it.vistafamiglia.document.dto.DocumentResponse;
import it.vistafamiglia.document.entity.DocVerificationStatus;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.dto.UserDto;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agent")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Agent Dashboard", description = "API pour la gestion du tableau de bord agent")
public class AgentController {

    private final AgentService agentService;
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir le dashboard agent", description = "Retourne les statistiques et dossiers assignés à l'agent connecté")
    public ResponseEntity<Map<String, Object>> getDashboard(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getAgentDashboard(agent));
    }

    @GetMapping("/dossiers/all")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir tous les dossiers assignés", description = "Retourne tous les dossiers assignés à l'agent connecté (y compris approuvés et rejetés)")
    public ResponseEntity<List<VisaDossier>> getAllDossiers(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getAllDossiers(agent));
    }

    @GetMapping("/dossiers")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les dossiers assignés", description = "Retourne tous les dossiers assignés à l'agent connecté")
    public ResponseEntity<List<VisaDossier>> getAssignedDossiers(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getAssignedDossiers(agent));
    }

    @GetMapping("/dossiers/pending")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les dossiers en attente", description = "Retourne les dossiers en attente assignés à l'agent connecté")
    public ResponseEntity<List<VisaDossier>> getPendingDossiers(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getDossiersByStatus(agent, DossierStatus.SUBMITTED));
    }

    @GetMapping("/dossiers/in-review")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les dossiers en révision", description = "Retourne les dossiers en révision assignés à l'agent connecté")
    public ResponseEntity<List<VisaDossier>> getInReviewDossiers(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getDossiersByStatus(agent, DossierStatus.IN_REVIEW));
    }

    @GetMapping("/dossiers/processed")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les dossiers traités", description = "Retourne les dossiers traités (approuvés/rejetés) assignés à l'agent connecté")
    public ResponseEntity<List<VisaDossier>> getProcessedDossiers(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getProcessedDossiers(agent));
    }

    // NOTE: L'auto-assignation par l'agent a été retirée.
    // Seul l'admin assigne un étudiant à un agent via /api/v1/admin/dossiers/{id}/assign/{agentId}
    // (cf. AdminController). Les dossiers sont ensuite visibles automatiquement par l'agent.

    @PostMapping("/dossiers/{dossierId}/review")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Mettre en révision", description = "Met un dossier en révision par l'agent ou l'administrateur. Les administrateurs peuvent gérer tous les dossiers.")
    public ResponseEntity<?> reviewDossier(@PathVariable UUID dossierId, @AuthenticationPrincipal User agent) {
        try {
            return ResponseEntity.ok(agentService.reviewDossier(dossierId, agent));
        } catch (RuntimeException e) {
            log.warn("Mise en révision refusée pour le dossier {}: {}", dossierId, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur lors de la mise en révision du dossier {}: {}", dossierId, e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("message", "Erreur lors de la mise en révision: " + e.getMessage()));
        }
    }

    @PostMapping("/dossiers/{dossierId}/approve")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Approuver un dossier", description = "Approuve un dossier par l'agent ou l'administrateur. Les administrateurs peuvent gérer tous les dossiers.")
    public ResponseEntity<?> approveDossier(@PathVariable UUID dossierId, @AuthenticationPrincipal User agent) {
        try {
            return ResponseEntity.ok(agentService.approveDossier(dossierId, agent));
        } catch (RuntimeException e) {
            log.warn("Approbation refusée pour le dossier {}: {}", dossierId, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur lors de l'approbation du dossier {}: {}", dossierId, e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("message", "Erreur lors de l'approbation: " + e.getMessage()));
        }
    }

    @PostMapping("/dossiers/{dossierId}/reject")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Rejeter un dossier", description = "Rejette un dossier avec une raison par l'agent ou l'administrateur. Les administrateurs peuvent gérer tous les dossiers.")
    public ResponseEntity<?> rejectDossier(
            @PathVariable UUID dossierId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal User agent) {
        try {
            String reason = request.get("reason");
            return ResponseEntity.ok(agentService.rejectDossier(dossierId, reason, agent));
        } catch (RuntimeException e) {
            log.warn("Rejet refusé pour le dossier {}: {}", dossierId, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur lors du rejet du dossier {}: {}", dossierId, e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("message", "Erreur lors du rejet: " + e.getMessage()));
        }
    }

    @GetMapping("/documents/pending")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les documents en attente", description = "Retourne les documents uploadés (UPLOADED) dans les dossiers accessibles par l'agent")
    public ResponseEntity<List<DocumentResponse>> getDocumentsPending(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getDocumentsForAgent(agent, DocVerificationStatus.UPLOADED));
    }

    @GetMapping("/documents/in-review")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les documents en révision", description = "Retourne les documents IN_REVIEW dans les dossiers accessibles par l'agent")
    public ResponseEntity<List<DocumentResponse>> getDocumentsInReview(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getDocumentsForAgent(agent, DocVerificationStatus.IN_REVIEW));
    }

    // ── Profil agent self-service ────────────────────────────────────

    /** Consulter son propre profil */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Mon profil agent", description = "Retourne le profil de l'agent connecté")
    public ResponseEntity<UserDto> getMyProfile(@AuthenticationPrincipal User agent) {
        if (agent == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userMapper.toDto(agent));
    }

    /** Mettre à jour son propre profil (firstName, lastName, preferredLocale) */
    @PatchMapping("/profile")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Modifier mon profil agent")
    public ResponseEntity<?> updateMyProfile(
            @AuthenticationPrincipal User agent,
            @RequestBody java.util.Map<String, String> body) {
        if (agent == null) return ResponseEntity.status(401).build();
        try {
            it.vistafamiglia.user.dto.MiseAJourUserRequest req = new it.vistafamiglia.user.dto.MiseAJourUserRequest();
            if (body.containsKey("firstName"))      req.setFirstName(body.get("firstName"));
            if (body.containsKey("lastName"))       req.setLastName(body.get("lastName"));
            if (body.containsKey("preferredLocale"))req.setPreferredLocale(body.get("preferredLocale"));
            User updated = userService.updateProfile(agent, req);
            return ResponseEntity.ok(userMapper.toDto(updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Supprimer son propre compte (soft delete) */
    @DeleteMapping("/profile")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Supprimer mon compte agent (soft delete)")
    public ResponseEntity<Map<String, String>> deleteMyAccount(
            @AuthenticationPrincipal User agent,
            @RequestBody(required = false) java.util.Map<String, String> body) {
        if (agent == null) return ResponseEntity.status(401).build();
        try {
            String reason = body != null ? body.get("reason") : null;
            userService.softDeleteUser(agent.getId(), reason);
            return ResponseEntity.ok(Map.of("message", "Votre compte a été supprimé.", "status", "DELETED"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/dossiers/{dossierId}")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Obtenir les détails d'un dossier", description = "Retourne les détails d'un dossier assigné à l'agent ou disponible pour assignation. Les administrateurs peuvent accéder à tous les dossiers.")
    public ResponseEntity<?> getDossierDetails(@PathVariable UUID dossierId, @AuthenticationPrincipal User agent) {
        log.debug("Contrôleur - Récupération des détails du dossier {} par l'agent {}", dossierId, agent.getEmail());
        try {
            return ResponseEntity.ok(agentService.getDossierDetails(dossierId, agent));
        } catch (RuntimeException e) {
            log.warn("Erreur lors de la récupération des détails: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur inattendue lors de la récupération des détails: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lors de la récupération des détails du dossier"));
        }
    }
}