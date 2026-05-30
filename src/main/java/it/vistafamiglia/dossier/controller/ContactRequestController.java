package it.vistafamiglia.dossier.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.dossier.entity.ContactRequest;
import it.vistafamiglia.dossier.repository.ContactRequestRepository;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur REST pour la gestion des demandes de contact agent.
 * Utilisé par l'admin pour lister/assigner et par l'agent pour traiter.
 */
@RestController
@RequestMapping("/api/v1/contact-requests")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Contact Requests", description = "Gestion des demandes de contact étudiant → agent")
public class ContactRequestController {

    private final ContactRequestRepository contactRequestRepository;
    private final UserRepository userRepository;

    // ─── ADMIN : lister toutes les demandes ───────────────────────

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Transactional(readOnly = true)
    @Operation(summary = "Lister toutes les demandes de contact")
    public ResponseEntity<List<Map<String, Object>>> listAll() {
        List<ContactRequest> requests = contactRequestRepository.findAllByOrderByCreatedAtDesc();
        List<Map<String, Object>> result = requests.stream()
                .map(this::toMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // ─── ADMIN : compteurs par statut ─────────────────────────────

    @GetMapping("/counts")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Compteurs de demandes par statut")
    public ResponseEntity<Map<String, Long>> getCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("pending", contactRequestRepository.countByStatus("PENDING"));
        counts.put("assigned", contactRequestRepository.countByStatus("ASSIGNED"));
        counts.put("resolved", contactRequestRepository.countByStatus("RESOLVED"));
        counts.put("total", contactRequestRepository.count());
        return ResponseEntity.ok(counts);
    }

    // ─── ADMIN : assigner un agent à une demande ──────────────────

    @PatchMapping("/{requestId}/assign")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Transactional
    @Operation(summary = "Assigner un agent à une demande de contact")
    public ResponseEntity<?> assignAgent(
            @PathVariable UUID requestId,
            @RequestBody Map<String, String> body) {

        String agentIdStr = body.get("agentId");
        if (agentIdStr == null || agentIdStr.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le champ agentId est requis"));
        }

        ContactRequest request = contactRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée: " + requestId));

        User agent = userRepository.findById(UUID.fromString(agentIdStr))
                .orElseThrow(() -> new RuntimeException("Agent non trouvé: " + agentIdStr));

        request.setAssignedAgent(agent);
        request.setStatus("ASSIGNED");
        request.setAssignedAt(Instant.now());
        contactRequestRepository.save(request);

        log.info("Demande {} assignée à l'agent {} ({})", requestId, agent.getEmail(), agentIdStr);

        return ResponseEntity.ok(Map.of(
                "message", "Agent assigné avec succès",
                "requestId", requestId.toString(),
                "agentName", (agent.getFirstName() != null ? agent.getFirstName() : "") + " " +
                             (agent.getLastName() != null ? agent.getLastName() : ""),
                "status", "ASSIGNED"
        ));
    }

    // ─── AGENT : voir les demandes qui lui sont assignées ─────────

    @GetMapping("/my-requests")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Transactional(readOnly = true)
    @Operation(summary = "Demandes assignées à l'agent connecté")
    public ResponseEntity<List<Map<String, Object>>> myRequests(@AuthenticationPrincipal User currentUser) {
        List<ContactRequest> requests = contactRequestRepository.findByAssignedAgent_Id(currentUser.getId());
        // Trier par date décroissante
        requests.sort(Comparator.comparing(ContactRequest::getCreatedAt).reversed());
        List<Map<String, Object>> result = requests.stream()
                .map(this::toMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // ─── AGENT : marquer une demande comme résolue ────────────────

    @PatchMapping("/{requestId}/resolve")
    @PreAuthorize("hasAnyRole('ROLE_AGENT', 'ROLE_ADMIN')")
    @Transactional
    @Operation(summary = "Marquer une demande comme résolue")
    public ResponseEntity<?> resolve(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal User currentUser) {

        ContactRequest request = contactRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée: " + requestId));

        // Vérifier que l'agent est bien assigné (ou admin)
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> r.name().equals("ROLE_ADMIN"));
        if (!isAdmin && (request.getAssignedAgent() == null ||
                !request.getAssignedAgent().getId().equals(currentUser.getId()))) {
            return ResponseEntity.status(403).body(Map.of("error", "Vous n'êtes pas assigné à cette demande"));
        }

        request.setStatus("RESOLVED");
        request.setResolvedAt(Instant.now());
        contactRequestRepository.save(request);

        log.info("Demande {} marquée comme résolue par {}", requestId, currentUser.getEmail());

        return ResponseEntity.ok(Map.of("message", "Demande marquée comme résolue", "status", "RESOLVED"));
    }

    // ─── ÉTUDIANT : voir le statut de ses demandes ────────────────

    @GetMapping("/my-status")
    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    @Operation(summary = "Statut des demandes de l'étudiant connecté")
    public ResponseEntity<List<Map<String, Object>>> myStatus(@AuthenticationPrincipal User currentUser) {
        List<ContactRequest> requests = contactRequestRepository.findByRequester_Id(currentUser.getId());
        requests.sort(Comparator.comparing(ContactRequest::getCreatedAt).reversed());

        List<Map<String, Object>> result = requests.stream().map(r -> {
            Hibernate.initialize(r.getDossier());
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getId().toString());
            map.put("subject", r.getSubject());
            map.put("status", r.getStatus());
            map.put("createdAt", r.getCreatedAt().toString());
            map.put("dossierId", r.getDossier().getId().toString());
            map.put("dossierNumber", r.getDossier().getDossierNumber());
            if (r.getAssignedAgent() != null) {
                Hibernate.initialize(r.getAssignedAgent());
                map.put("agentName", (r.getAssignedAgent().getFirstName() != null ? r.getAssignedAgent().getFirstName() : "") +
                        " " + (r.getAssignedAgent().getLastName() != null ? r.getAssignedAgent().getLastName() : ""));
            }
            if (r.getResolvedAt() != null) {
                map.put("resolvedAt", r.getResolvedAt().toString());
            }
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // ─── Helper : convertir ContactRequest en Map ─────────────────

    private Map<String, Object> toMap(ContactRequest r) {
        Hibernate.initialize(r.getRequester());
        Hibernate.initialize(r.getDossier());

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getId().toString());
        map.put("subject", r.getSubject());
        map.put("message", r.getMessage());
        map.put("preferredContactType", r.getPreferredContactType());
        map.put("status", r.getStatus());
        map.put("createdAt", r.getCreatedAt().toString());

        // Requester info
        map.put("requesterName", (r.getRequester().getFirstName() != null ? r.getRequester().getFirstName() : "") +
                " " + (r.getRequester().getLastName() != null ? r.getRequester().getLastName() : ""));
        map.put("requesterEmail", r.getRequester().getEmail());
        map.put("requesterId", r.getRequester().getId().toString());

        // Dossier info
        map.put("dossierId", r.getDossier().getId().toString());
        map.put("dossierNumber", r.getDossier().getDossierNumber());

        // Agent info (si assigné)
        if (r.getAssignedAgent() != null) {
            Hibernate.initialize(r.getAssignedAgent());
            map.put("assignedAgentId", r.getAssignedAgent().getId().toString());
            map.put("assignedAgentName", (r.getAssignedAgent().getFirstName() != null ? r.getAssignedAgent().getFirstName() : "") +
                    " " + (r.getAssignedAgent().getLastName() != null ? r.getAssignedAgent().getLastName() : ""));
            map.put("assignedAt", r.getAssignedAt() != null ? r.getAssignedAt().toString() : null);
        }
        if (r.getResolvedAt() != null) {
            map.put("resolvedAt", r.getResolvedAt().toString());
        }

        return map;
    }
}
