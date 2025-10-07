package it.vistafamiglia.agent.controller;

import it.vistafamiglia.agent.service.AgentService;
import it.vistafamiglia.dossier.dto.DossierResponse;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.mapper.DossierMapper;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Contrôleur REST pour les fonctionnalités agent VisApp.
 * 
 * Ce contrôleur expose les endpoints permettant aux agents de :
 * - Accompagner les étudiants
 * - Valider les dossiers
 * - Suivre les procédures
 * - Gérer les documents
 */
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@Tag(name = "Agent VisApp", description = "Endpoints pour les fonctionnalités agent")
public class AgentController {

    private final AgentService agentService;
    private final DossierService dossierService;
    private final DossierMapper dossierMapper;

    /**
     * Méthode utilitaire pour mapper les dossiers vers DossierResponse
     */
    private List<DossierResponse> mapDossiersToResponse(List<VisaDossier> dossiers) {
        return dossiers.stream()
                .map(dossier -> {
                    System.out.println("=== DEBUG: Mapping dossier ID: " + dossier.getId() + 
                                     ", Status: " + dossier.getDossierStatus() + 
                                     ", RejectionReason: " + dossier.getRejectionReason());
                    
                    DossierResponse response = dossierMapper.toResponse(dossier);
                    boolean isComplete = dossierService.isDossierComplete(dossier);
                    List<String> missingDocuments = dossierService.getMissingDocuments(dossier.getId());
                    
                    System.out.println("=== DEBUG: Mapped response status: " + response.status());
                    
                    return new DossierResponse(
                        response.id(),
                        response.dossierNumber(),
                        response.visaCountry(),
                        response.status(),
                        response.createdAt(),
                        response.submittedAt(),
                        response.rejectionReason(),
                        response.owner(),
                        isComplete,
                        missingDocuments.size(),
                        missingDocuments
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Dashboard agent - Statistiques générales
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Dashboard agent", description = "Récupère les statistiques et informations du dashboard agent")
    public ResponseEntity<Map<String, Object>> getDashboard(@AuthenticationPrincipal User agent) {
        Map<String, Object> dashboard = agentService.getAgentStats(agent);
        return ResponseEntity.ok(dashboard);
    }

    /**
     * Récupère tous les dossiers assignés à l'agent
     */
    @GetMapping("/dossiers")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Dossiers assignés", description = "Récupère tous les dossiers assignés à l'agent")
    public ResponseEntity<List<VisaDossier>> getAssignedDossiers(@AuthenticationPrincipal User agent) {
        List<VisaDossier> dossiers = agentService.getAssignedDossiers(agent);
        return ResponseEntity.ok(dossiers);
    }

    /**
     * Récupère les dossiers en attente de traitement
     */
    @GetMapping("/dossiers/pending")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Dossiers en attente", description = "Récupère les dossiers en attente de traitement")
    public ResponseEntity<List<VisaDossier>> getPendingDossiers() {
        List<VisaDossier> dossiers = agentService.getPendingDossiers();
        return ResponseEntity.ok(dossiers);
    }

    /**
     * Récupère les dossiers en cours de révision
     */
    @GetMapping("/dossiers/in-review")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Dossiers en révision", description = "Récupère les dossiers en cours de révision")
    public ResponseEntity<List<VisaDossier>> getInReviewDossiers() {
        List<VisaDossier> dossiers = agentService.getInReviewDossiers();
        return ResponseEntity.ok(dossiers);
    }

    /**
     * Récupère tous les dossiers traités (approuvés et rejetés)
     */
    @GetMapping("/dossiers/processed")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Dossiers traités", description = "Récupère tous les dossiers approuvés et rejetés")
    public ResponseEntity<List<DossierResponse>> getProcessedDossiers() {
        List<VisaDossier> dossiers = agentService.getProcessedDossiers();
        return ResponseEntity.ok(mapDossiersToResponse(dossiers));
    }

    /**
     * Récupère tous les dossiers (tous statuts)
     */
    @GetMapping("/dossiers/all")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Tous les dossiers", description = "Récupère tous les dossiers de tous statuts")
    public ResponseEntity<List<DossierResponse>> getAllDossiers() {
        List<VisaDossier> dossiers = agentService.getAllDossiers();
        return ResponseEntity.ok(mapDossiersToResponse(dossiers));
    }

    /**
     * Assigne un dossier à l'agent connecté
     */
    @PostMapping("/dossiers/{dossierId}/assign")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Assigner un dossier", description = "Assigne un dossier à l'agent connecté")
    public ResponseEntity<Map<String, String>> assignDossier(
            @PathVariable Long dossierId,
            @AuthenticationPrincipal User agent) {
        
        agentService.assignDossierToAgent(dossierId, agent);
        
        Map<String, String> response = Map.of(
            "message", "Dossier assigné avec succès",
            "dossierId", dossierId.toString(),
            "agentId", agent.getId().toString()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les documents en attente de vérification
     */
    @GetMapping("/documents/pending")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Documents en attente", description = "Récupère les documents en attente de vérification")
    public ResponseEntity<List<Document>> getDocumentsPendingVerification() {
        List<Document> documents = agentService.getDocumentsPendingVerification();
        return ResponseEntity.ok(documents);
    }

    /**
     * Récupère les documents en cours de révision
     */
    @GetMapping("/documents/in-review")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Documents en révision", description = "Récupère les documents en cours de révision")
    public ResponseEntity<List<Document>> getDocumentsInReview() {
        List<Document> documents = agentService.getDocumentsInReview();
        return ResponseEntity.ok(documents);
    }

    /**
     * Récupère les détails d'un dossier spécifique
     */
    @GetMapping("/dossiers/{dossierId}")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Détails d'un dossier", description = "Récupère les détails d'un dossier spécifique")
    public ResponseEntity<VisaDossier> getDossierDetails(@PathVariable Long dossierId) {
        VisaDossier dossier = dossierService.get(dossierId);
        return ResponseEntity.ok(dossier);
    }

    /**
     * Approuve un dossier
     */
    @PostMapping("/dossiers/{dossierId}/approve")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Approuver un dossier", description = "Approuve un dossier de visa")
    public ResponseEntity<Map<String, String>> approveDossier(@PathVariable Long dossierId) {
        dossierService.approve(dossierId);
        
        Map<String, String> response = Map.of(
            "message", "Dossier approuvé avec succès",
            "dossierId", dossierId.toString(),
            "status", "APPROVED"
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Rejette un dossier
     */
    @PostMapping("/dossiers/{dossierId}/reject")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Rejeter un dossier", description = "Rejette un dossier de visa avec une raison")
    public ResponseEntity<Map<String, String>> rejectDossier(
            @PathVariable Long dossierId,
            @RequestBody Map<String, String> body) {
        
        System.out.println("=== DEBUG: Requête de rejet reçue pour dossier " + dossierId + " ===");
        System.out.println("=== DEBUG: Body reçu: " + body + " ===");
        
        String reason = body.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            reason = "Raison non spécifiée";
        }
        
        System.out.println("=== DEBUG: Raison de rejet: " + reason + " ===");
        
        dossierService.reject(dossierId, reason);
        
        Map<String, String> response = Map.of(
            "message", "Dossier rejeté avec succès",
            "dossierId", dossierId.toString(),
            "status", "REJECTED",
            "reason", reason
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Retire un dossier de la liste de l'agent (ne supprime pas le dossier source de l'étudiant)
     */
    @DeleteMapping("/dossiers/{dossierId}")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Retirer un dossier de ma liste", description = "Retire un dossier de la vue de l'agent sans supprimer le dossier source de l'étudiant")
    public ResponseEntity<Map<String, String>> removeDossierFromAgentList(@PathVariable Long dossierId) {
        // TODO: Implémenter la logique d'archivage/retrait de vue pour l'agent
        // Pour l'instant, on ne fait rien pour ne pas affecter le dossier de l'étudiant
        
        Map<String, String> response = Map.of(
            "message", "Dossier retiré de votre liste avec succès",
            "dossierId", dossierId.toString(),
            "note", "Le dossier reste visible pour l'étudiant"
        );
        
        return ResponseEntity.ok(response);
    }
}
