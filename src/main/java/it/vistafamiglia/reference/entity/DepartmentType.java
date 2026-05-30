package it.vistafamiglia.reference.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entité représentant un type de département dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les différents départements ou services
 * au sein de VisApp Famiglia. Elle est utilisée pour catégoriser
 * les agents selon leur domaine d'expertise et leurs responsabilités.</p>
 *
 * <p>Les types de départements sont utilisés pour :
 * <ul>
 *   <li>Formulaires d'inscription des agents</li>
 *   <li>Catégorisation des agents par service</li>
 *   <li>Gestion des permissions et accès</li>
 *   <li>Routage des demandes et tickets</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "department_types")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentType {

    /**
     * Identifiant unique du type de département.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code unique du type de département.
     *
     * <p>Code court et standardisé pour identifier le département
     * (ex: "VALIDATION", "SUPPORT", "ADMIN", "FINANCE").
     * Utilisé pour les validations et l'intégration avec d'autres systèmes.</p>
     */
    @Column(name = "code", unique = true, nullable = false)
    private String code;

    /**
     * Nom du type de département.
     *
     * <p>Nom descriptif du département tel qu'il apparaît dans les listes
     * déroulantes (ex: "Validation des documents", "Support client", "Administration").</p>
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Description du type de département.
     *
     * <p>Description détaillée du département, incluant les informations
     * sur les responsabilités et les services fournis.</p>
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Statut d'activation du type de département.
     *
     * <p>Indique si ce type de département est actuellement disponible dans les listes
     * déroulantes. Permet de désactiver temporairement certains départements
     * sans les supprimer de la base de données.</p>
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Ordre d'affichage dans les listes.
     *
     * <p>Numéro utilisé pour trier les types de départements dans les listes
     * déroulantes. Les types avec un ordre plus petit apparaissent en premier.</p>
     */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
}
