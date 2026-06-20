package it.vistafamiglia.premium.controller;

import it.vistafamiglia.premium.entity.PremiumPack;
import it.vistafamiglia.premium.repository.PremiumPackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

/**
 * CRUD packs premium.
 *
 * GET  /public  — page publique (pas d'auth)
 * GET  /        — admin, tous les packs
 * POST /        — admin, creer
 * PUT  /{id}    — admin, modifier
 * DELETE /{id}  — admin, supprimer
 */
@RestController
@RequestMapping("/api/v1/premium-packs")
@RequiredArgsConstructor
public class PremiumPackController {

    private final PremiumPackRepository repo;

    // ── PUBLIC ────────────────────────────────────────────────

    @GetMapping("/public")
    public ResponseEntity<List<Map<String, Object>>> getPublicPacks() {
        List<PremiumPack> packs = repo.findByActiveTrueOrderBySortOrderAsc();
        return ResponseEntity.ok(packs.stream().map(this::toMap).toList());
    }

    // ── ADMIN ─────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> listAll() {
        List<PremiumPack> packs = repo.findAllByOrderBySortOrderAsc();
        return ResponseEntity.ok(packs.stream().map(this::toMap).toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        PremiumPack pack = buildFromBody(new PremiumPack(), body);
        pack.setCreatedAt(Instant.now());
        repo.save(pack);
        return ResponseEntity.ok(toMap(pack));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return repo.findById(id).map(pack -> {
            buildFromBody(pack, body);
            pack.setUpdatedAt(Instant.now());
            repo.save(pack);
            return ResponseEntity.ok(toMap(pack));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Pack supprime"));
    }

    // ── Helpers ───────────────────────────────────────────────

    private PremiumPack buildFromBody(PremiumPack pack, Map<String, Object> b) {
        if (b.containsKey("name"))         pack.setName((String) b.get("name"));
        if (b.containsKey("price"))        pack.setPrice(((Number) b.get("price")).longValue());
        if (b.containsKey("currency"))     pack.setCurrency((String) b.get("currency"));
        if (b.containsKey("tierLabel"))    pack.setTierLabel((String) b.get("tierLabel"));
        if (b.containsKey("features"))     pack.setFeatures((String) b.get("features"));
        if (b.containsKey("recommended"))  pack.setRecommended((Boolean) b.get("recommended"));
        if (b.containsKey("sortOrder"))    pack.setSortOrder(((Number) b.get("sortOrder")).intValue());
        if (b.containsKey("active"))       pack.setActive((Boolean) b.get("active"));
        if (b.containsKey("subscribeUrl")) pack.setSubscribeUrl((String) b.get("subscribeUrl"));
        if (b.containsKey("paymentInfo"))  pack.setPaymentInfo((String) b.get("paymentInfo"));
        return pack;
    }

    private Map<String, Object> toMap(PremiumPack p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",           p.getId().toString());
        m.put("name",         p.getName());
        m.put("price",        p.getPrice());
        m.put("currency",     p.getCurrency());
        m.put("tierLabel",    p.getTierLabel());
        m.put("features",     p.getFeatures());
        m.put("recommended",  p.getRecommended());
        m.put("sortOrder",    p.getSortOrder());
        m.put("active",       p.getActive());
        m.put("subscribeUrl", p.getSubscribeUrl());
        m.put("paymentInfo",  p.getPaymentInfo());
        m.put("createdAt",    p.getCreatedAt() != null ? p.getCreatedAt().toString() : null);
        m.put("updatedAt",    p.getUpdatedAt() != null ? p.getUpdatedAt().toString() : null);
        return m;
    }
}
