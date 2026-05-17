package it.vistafamiglia.dossier.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dossier_status_history",
       indexes = @jakarta.persistence.Index(name = "idx_history_dossier", columnList = "dossier_id"))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class DossierStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private VisaDossier dossier;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status")
    private DossierStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private DossierStatus newStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_id")
    private User changedBy;

    @Builder.Default
    @Column(name = "changed_at", nullable = false)
    private Instant changedAt = Instant.now();

    @Column(name = "comment", length = 500)
    private String comment;
}
