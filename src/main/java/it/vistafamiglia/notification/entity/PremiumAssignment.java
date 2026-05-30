package it.vistafamiglia.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import it.vistafamiglia.user.entity.User;
import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant l'assignation d'un étudiant premium à un agent.
 *
 * Cette classe gère la relation entre les étudiants premium et les agents
 * qui leur sont assignés pour un suivi personnalisé. Elle permet de :
 * - Tracer les assignations
 * - Gérer les statuts d'assignation
 * - Historiser les changements d'agent
 * - Notifier les parties concernées
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "premium_assignments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PremiumAssignment {

    /**
     * Identifiant unique de l'assignation
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Étudiant premium assigné
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    /**
     * Agent assigné à l'étudiant
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private User agent;

    /**
     * Statut de l'assignation
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private AssignmentStatus status = AssignmentStatus.ACTIVE;

    /**
     * Date de création de l'assignation
     */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Date de dernière mise à jour
     */
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    /**
     * Date de fin de l'assignation (si applicable)
     */
    @Column(name = "ended_at")
    private Instant endedAt;

    /**
     * Raison de l'assignation
     */
    @Column(name = "assignment_reason", length = 500)
    private String assignmentReason;

    /**
     * Notes additionnelles de l'admin
     */
    @Column(name = "admin_notes", length = 1000)
    private String adminNotes;

    /**
     * Énumération des statuts d'assignation
     */
    public enum AssignmentStatus {
        ACTIVE("Actif", "Assignation active"),
        INACTIVE("Inactif", "Assignation désactivée"),
        COMPLETED("Terminé", "Assignation terminée"),
        SUSPENDED("Suspendu", "Assignation suspendue");

        private final String displayName;
        private final String description;

        AssignmentStatus(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }
    }
}
