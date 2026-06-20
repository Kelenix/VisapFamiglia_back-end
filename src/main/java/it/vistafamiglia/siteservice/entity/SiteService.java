package it.vistafamiglia.siteservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "site_services", indexes = {
    @Index(name = "idx_site_service_sort", columnList = "sort_order"),
    @Index(name = "idx_site_service_active", columnList = "active")
})
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SiteService {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "icon_class", nullable = false, length = 100)
    private String iconClass;

    @Column(name = "icon_color", nullable = false, length = 20)
    @Builder.Default
    private String iconColor = "green";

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
