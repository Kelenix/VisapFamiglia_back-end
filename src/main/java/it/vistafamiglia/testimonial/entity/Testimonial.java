package it.vistafamiglia.testimonial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "testimonials", indexes = {
    @Index(name = "idx_testimonial_sort", columnList = "sort_order"),
    @Index(name = "idx_testimonial_active", columnList = "active")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Testimonial {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "author_name", nullable = false, length = 100)
    private String authorName;

    @Column(name = "author_role", nullable = false, length = 100)
    private String authorRole;

    @Column(nullable = false, length = 1000)
    private String text;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
