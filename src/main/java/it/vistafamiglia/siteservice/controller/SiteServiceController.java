package it.vistafamiglia.siteservice.controller;

import it.vistafamiglia.siteservice.entity.SiteService;
import it.vistafamiglia.siteservice.repository.SiteServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/site-services")
@RequiredArgsConstructor
public class SiteServiceController {

    private final SiteServiceRepository repo;

    @GetMapping("/public")
    public ResponseEntity<List<Map<String, Object>>> getPublic() {
        return ResponseEntity.ok(repo.findByActiveTrueOrderBySortOrderAsc()
                .stream().map(this::toMap).toList());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> listAll() {
        return ResponseEntity.ok(repo.findAllByOrderBySortOrderAsc()
                .stream().map(this::toMap).toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        SiteService s = build(new SiteService(), body);
        s.setCreatedAt(Instant.now());
        repo.save(s);
        return ResponseEntity.ok(toMap(s));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return repo.findById(id).map(s -> {
            build(s, body);
            repo.save(s);
            return ResponseEntity.ok(toMap(s));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Service supprime"));
    }

    private SiteService build(SiteService s, Map<String, Object> b) {
        if (b.containsKey("title"))       s.setTitle((String) b.get("title"));
        if (b.containsKey("description")) s.setDescription((String) b.get("description"));
        if (b.containsKey("iconClass"))   s.setIconClass((String) b.get("iconClass"));
        if (b.containsKey("iconColor"))   s.setIconColor((String) b.get("iconColor"));
        if (b.containsKey("sortOrder"))   s.setSortOrder(((Number) b.get("sortOrder")).intValue());
        if (b.containsKey("active"))      s.setActive((Boolean) b.get("active"));
        return s;
    }

    private Map<String, Object> toMap(SiteService s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",          s.getId().toString());
        m.put("title",       s.getTitle());
        m.put("description", s.getDescription());
        m.put("iconClass",   s.getIconClass());
        m.put("iconColor",   s.getIconColor());
        m.put("sortOrder",   s.getSortOrder());
        m.put("active",      s.getActive());
        m.put("createdAt",   s.getCreatedAt() != null ? s.getCreatedAt().toString() : null);
        return m;
    }
}
