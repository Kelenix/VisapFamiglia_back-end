package it.vistafamiglia.document.entity;

import it.vistafamiglia.dossier.entity.VisaDossier;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant l'assignation d'un document à un dossier de visa.
 *
 * <p>Cette entité gère la relation many-to-many entre les documents et les dossiers
 * de visa via une table de liaison. Elle permet de lier un document spécifique
 * à un dossier de visa avec un type d'assignation.</p>
 *
 * @author Vistafamiglia
 * @since 2025
 * @see Document
 * @see VisaDossier
 */
@Entity
@Table(name = "document_assignments", indexes = {
    @jakarta.persistence.Index(name = "idx_docassign_dossier",  columnList = "dossier_id"),
    @jakarta.persistence.Index(name = "idx_docassign_document", columnList = "document_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentAssignment {

    /**
     * Identifiant unique de l'assignation.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Document assigné.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    /**
     * Dossier de visa auquel le document est assigné.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private VisaDossier dossier;

    /**
     * Type d'assignation du document.
     * 
     * <p>Exemples de valeurs possibles :
     * <ul>
     *   <li>REQUIRED : Document requis pour le dossier</li>
     *   <li>SUPPORTING : Document de support</li>
     *   <li>ADDITIONAL : Document supplémentaire</li>
     * </ul></p>
     */
    @Column(name = "assignment_type", nullable = false)
    private String assignmentType;

    /**
     * Date de création de l'assignation.
     */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /**
     * Crée une nouvelle assignation de document.
     *
     * @param document Le document à assigner
     * @param dossier Le dossier de visa
     * @param assignmentType Le type d'assignation
     * @return Une nouvelle instance de DocumentAssignment
     */
    public static DocumentAssignment create(Document document, VisaDossier dossier, String assignmentType) {
        return DocumentAssignment.builder()
                .document(document)
                .dossier(dossier)
                .assignmentType(assignmentType)
                .createdAt(Instant.now())
                .build();
    }
}
