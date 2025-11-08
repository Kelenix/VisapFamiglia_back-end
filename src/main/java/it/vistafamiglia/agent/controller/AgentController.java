package it.vistafamiglia.agent.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.agent.service.AgentService;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@Tag(name = "Agent Dashboard", description = "API pour la gestion du tableau de bord agent")
public class AgentController {

    private final AgentService agentService;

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

    @PostMapping("/dossiers/{dossierId}/assign")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "S'assigner un dossier", description = "Permet à l'agent de s'assigner un dossier disponible")
    public ResponseEntity<?> assignDossier(@PathVariable Long dossierId, @AuthenticationPrincipal User agent) {
        System.out.println("=== DEBUG: Tentative d'assignation du dossier " + dossierId + " par l'agent " + agent.getEmail());
        try {
            return ResponseEntity.ok(agentService.assignDossierToAgent(dossierId, agent));
        } catch (RuntimeException e) {
            System.out.println("=== DEBUG: Erreur lors de l'assignation: " + e.getMessage() + " ===");
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur inattendue lors de l'assignation: " + e.getMessage() + " ===");
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lors de l'assignation du dossier"));
        }
    }

    @GetMapping("/dossiers/available")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les dossiers disponibles", description = "Retourne les dossiers non assignés que l'agent peut s'assigner")
    public ResponseEntity<List<VisaDossier>> getAvailableDossiers(@AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.getAvailableDossiers());
    }

    @PostMapping("/dossiers/{dossierId}/review")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Mettre en révision", description = "Met un dossier en révision par l'agent ou l'administrateur. Les administrateurs peuvent gérer tous les dossiers.")
    public ResponseEntity<VisaDossier> reviewDossier(@PathVariable Long dossierId, @AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.reviewDossier(dossierId, agent));
    }

    @PostMapping("/dossiers/{dossierId}/approve")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Approuver un dossier", description = "Approuve un dossier par l'agent ou l'administrateur. Les administrateurs peuvent gérer tous les dossiers.")
    public ResponseEntity<VisaDossier> approveDossier(@PathVariable Long dossierId, @AuthenticationPrincipal User agent) {
        return ResponseEntity.ok(agentService.approveDossier(dossierId, agent));
    }

    @PostMapping("/dossiers/{dossierId}/reject")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Rejeter un dossier", description = "Rejette un dossier avec une raison par l'agent ou l'administrateur. Les administrateurs peuvent gérer tous les dossiers.")
    public ResponseEntity<VisaDossier> rejectDossier(
            @PathVariable Long dossierId, 
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal User agent) {
        String reason = request.get("reason");
        return ResponseEntity.ok(agentService.rejectDossier(dossierId, reason, agent));
    }

    @GetMapping("/documents/pending")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les documents en attente", description = "Retourne les documents en attente de vérification pour l'agent")
    public ResponseEntity<List<Object>> getDocumentsPending(@AuthenticationPrincipal User agent) {
        // Pour l'instant, retourner une liste vide car nous n'avons pas encore implémenté la gestion des documents
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/documents/in-review")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Obtenir les documents en révision", description = "Retourne les documents en cours de révision pour l'agent")
    public ResponseEntity<List<Object>> getDocumentsInReview(@AuthenticationPrincipal User agent) {
        // Pour l'instant, retourner une liste vide car nous n'avons pas encore implémenté la gestion des documents
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/dossiers/{dossierId}")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Operation(summary = "Obtenir les détails d'un dossier", description = "Retourne les détails d'un dossier assigné à l'agent ou disponible pour assignation. Les administrateurs peuvent accéder à tous les dossiers.")
    public ResponseEntity<?> getDossierDetails(@PathVariable Long dossierId, @AuthenticationPrincipal User agent) {
        System.out.println("=== DEBUG: Contrôleur - Récupération des détails du dossier " + dossierId + " par l'agent " + agent.getEmail());
        try {
            return ResponseEntity.ok(agentService.getDossierDetails(dossierId, agent));
        } catch (RuntimeException e) {
            System.out.println("=== DEBUG: Erreur lors de la récupération des détails: " + e.getMessage() + " ===");
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur inattendue lors de la récupération des détails: " + e.getMessage() + " ===");
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lors de la récupération des détails du dossier"));
        }
    }
}