package it.vistafamiglia.dossier.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant une demande de contact avec un agent Visa pour un dossier.
 *
 * <p>Persiste les demandes de contact envoyées par les étudiants/parents
 * afin que les agents puissent les traiter. Chaque demande est liée à un dossier
 * et à l'utilisateur émetteur.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "contact_requests", indexes = {
    @Index(name = "idx_contact_dossier", columnList = "dossier_id"),
    @Index(name = "idx_contact_requester", columnList = "requester_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /** Dossier concerné par la demande de contact. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private VisaDossier dossier;

    /** Utilisateur qui fait la demande (étudiant ou parent). */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    /** Sujet de la demande (max 200 chars). */
    @Column(name = "subject", nullable = false, length = 200)
    private String subject;

    /** Message détaillé (max 2000 chars). */
    @Column(name = "message", nullable = false, length = 2000)
    private String message;

    /** Mode de contact préféré (EMAIL, PHONE, CHAT, TICKET). */
    @Column(name = "preferred_contact_type", nullable = false, length = 20)
    private String preferredContactType;

    /** Agent assigné par l'admin pour traiter la demande. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    /** Statut de la demande (PENDING, ASSIGNED, RESOLVED). */
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    /** Date de création de la demande. */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /** Date d'assignation à un agent. */
    @Column(name = "assigned_at")
    private Instant assignedAt;

    /** Date de résolution. */
    @Column(name = "resolved_at")
    private Instant resolvedAt;
}
