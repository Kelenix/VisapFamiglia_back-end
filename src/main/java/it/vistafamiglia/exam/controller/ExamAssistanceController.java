package it.vistafamiglia.exam.controller;

import it.vistafamiglia.exam.entity.ExamAssistanceRequest;
import it.vistafamiglia.exam.repository.ExamAssistanceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

/**
 * Controller pour les demandes d'assistance aux examens.
 *
 * - POST /submit : public (pas d'auth requise) — soumettre une demande
 * - GET  /        : admin — lister toutes les demandes
 * - GET  /counts  : admin — comptes par statut
 * - PATCH /{id}/status : admin — changer le statut
 * - PATCH /{id}/note   : admin — ajouter une note admin
 * - DELETE /{id}       : admin — supprimer une demande
 */
@RestController
@RequestMapping("/api/v1/exam-assistance")
@RequiredArgsConstructor
public class ExamAssistanceController {

    private final ExamAssistanceRequestRepository repository;

    // ── PUBLIC ────────────────────────────────────────────────────────────

    /**
     * Soumettre une demande d'assistance (formulaire public).
     */
    @PostMapping("/submit")
    public ResponseEntity<?> submitRequest(@RequestBody Map<String, String> body) {
        String fullName    = body.getOrDefault("fullName", "").trim();
        String email       = body.getOrDefault("email", "").trim();
        String whatsapp    = body.getOrDefault("whatsappNumber", "").trim();
        String country     = body.getOrDefault("countryOfResidence", "").trim();
        String examType    = body.getOrDefault("examType", "").trim();
        String examTitle   = body.getOrDefault("examTitle", "").trim();
        String message     = body.getOrDefault("message", "").trim();

        // Validation basique
        List<String> errors = new ArrayList<>();
        if (fullName.isEmpty())  errors.add("Le nom complet est requis");
        if (email.isEmpty())     errors.add("L'email est requis");
        if (whatsapp.isEmpty())  errors.add("Le numero WhatsApp est requis");
        if (country.isEmpty())   errors.add("Le pays de residence est requis");
        if (examType.isEmpty())  errors.add("Le type d'examen est requis");
        if (examTitle.isEmpty()) errors.add("L'intitule de l'examen est requis");

        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("errors", errors));
        }

        ExamAssistanceRequest req = ExamAssistanceRequest.builder()
                .fullName(fullName)
                .email(email)
                .whatsappNumber(whatsapp)
                .countryOfResidence(country)
                .examType(examType)
                .examTitle(examTitle)
                .message(message.isEmpty() ? null : message)
                .build();

        repository.save(req);

        return ResponseEntity.ok(Map.of(
                "message", "Votre demande a ete envoyee avec succes. Nous vous contacterons bientot.",
                "id", req.getId().toString()
        ));
    }

    // ── ADMIN ─────────────────────────────────────────────────────────────

    /**
     * Lister toutes les demandes (admin).
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> listAll() {
        List<ExamAssistanceRequest> requests = repository.findAllByOrderByCreatedAtDesc();
        List<Map<String, Object>> result = requests.stream().map(this::toMap).toList();
        return ResponseEntity.ok(result);
    }

    /**
     * Comptes par statut (admin).
     */
    @GetMapping("/counts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Long>> getCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("PENDING",     repository.countByStatus("PENDING"));
        counts.put("IN_PROGRESS", repository.countByStatus("IN_PROGRESS"));
        counts.put("COMPLETED",   repository.countByStatus("COMPLETED"));
        counts.put("CANCELLED",   repository.countByStatus("CANCELLED"));
        counts.put("total",       repository.count());
        return ResponseEntity.ok(counts);
    }

    /**
     * Changer le statut d'une demande (admin).
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStatus(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        String newStatus = body.getOrDefault("status", "").trim();
        List<String> validStatuses = List.of("PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED");
        if (!validStatuses.contains(newStatus)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Statut invalide"));
        }

        return repository.findById(id).map(req -> {
            req.setStatus(newStatus);
            req.setUpdatedAt(Instant.now());
            repository.save(req);
            return ResponseEntity.ok(toMap(req));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Ajouter/modifier une note admin (admin).
     */
    @PatchMapping("/{id}/note")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateNote(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        String note = body.getOrDefault("adminNote", "").trim();

        return repository.findById(id).map(req -> {
            req.setAdminNote(note.isEmpty() ? null : note);
            req.setUpdatedAt(Instant.now());
            repository.save(req);
            return ResponseEntity.ok(toMap(req));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Supprimer une demande (admin).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRequest(@PathVariable UUID id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Demande supprimee"));
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private Map<String, Object> toMap(ExamAssistanceRequest req) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",                 req.getId().toString());
        m.put("fullName",          req.getFullName());
        m.put("email",             req.getEmail());
        m.put("whatsappNumber",    req.getWhatsappNumber());
        m.put("countryOfResidence",req.getCountryOfResidence());
        m.put("examType",          req.getExamType());
        m.put("examTitle",         req.getExamTitle());
        m.put("message",           req.getMessage());
        m.put("status",            req.getStatus());
        m.put("adminNote",         req.getAdminNote());
        m.put("createdAt",         req.getCreatedAt() != null ? req.getCreatedAt().toString() : null);
        m.put("updatedAt",         req.getUpdatedAt() != null ? req.getUpdatedAt().toString() : null);
        return m;
    }
}
