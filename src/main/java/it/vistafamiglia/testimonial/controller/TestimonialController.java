package it.vistafamiglia.testimonial.controller;

import it.vistafamiglia.testimonial.entity.Testimonial;
import it.vistafamiglia.testimonial.repository.TestimonialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/testimonials")
@RequiredArgsConstructor
public class TestimonialController {

    private final TestimonialRepository repo;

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
        Testimonial t = build(new Testimonial(), body);
        t.setCreatedAt(Instant.now());
        repo.save(t);
        return ResponseEntity.ok(toMap(t));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return repo.findById(id).map(t -> {
            build(t, body);
            repo.save(t);
            return ResponseEntity.ok(toMap(t));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Temoignage supprime"));
    }

    private Testimonial build(Testimonial t, Map<String, Object> b) {
        if (b.containsKey("authorName")) t.setAuthorName((String) b.get("authorName"));
        if (b.containsKey("authorRole")) t.setAuthorRole((String) b.get("authorRole"));
        if (b.containsKey("text"))       t.setText((String) b.get("text"));
        if (b.containsKey("sortOrder"))  t.setSortOrder(((Number) b.get("sortOrder")).intValue());
        if (b.containsKey("active"))     t.setActive((Boolean) b.get("active"));
        return t;
    }

    private Map<String, Object> toMap(Testimonial t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",         t.getId().toString());
        m.put("authorName", t.getAuthorName());
        m.put("authorRole", t.getAuthorRole());
        m.put("text",       t.getText());
        m.put("sortOrder",  t.getSortOrder());
        m.put("active",     t.getActive());
        m.put("createdAt",  t.getCreatedAt() != null ? t.getCreatedAt().toString() : null);
        return m;
    }
}
