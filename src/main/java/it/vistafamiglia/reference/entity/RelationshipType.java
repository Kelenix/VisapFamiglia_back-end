package it.vistafamiglia.reference.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entité représentant un type de relation dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les différents types de relations possibles
 * entre les utilisateurs du système, notamment les relations familiales
 * entre parents et étudiants, et les relations entre garants et étudiants.</p>
 *
 * <p>Les types de relations sont utilisés pour :
 * <ul>
 *   <li>Formulaires d'inscription des parents</li>
 *   <li>Formulaires d'inscription des garants</li>
 *   <li>Validation des liens familiaux</li>
 *   <li>Gestion des permissions d'accès</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "relationship_types")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelationshipType {

    /**
     * Identifiant unique du type de relation.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code unique du type de relation.
     *
     * <p>Code court et standardisé pour identifier le type de relation
     * (ex: "PARENT", "TUTEUR", "ONCLE", "COUSIN", "AMI").
     * Utilisé pour les validations et l'intégration avec d'autres systèmes.</p>
     */
    @Column(name = "code", unique = true, nullable = false)
    private String code;

    /**
     * Nom du type de relation.
     *
     * <p>Nom descriptif du type de relation tel qu'il apparaît dans les listes
     * déroulantes (ex: "Parent", "Tuteur légal", "Oncle/Tante", "Cousin/Cousine").</p>
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Description du type de relation.
     *
     * <p>Description détaillée du type de relation, incluant les informations
     * sur les droits et responsabilités associés.</p>
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Catégorie de la relation.
     *
     * <p>Catégorie générale de la relation (ex: "FAMILLE", "GARANT", "AUTRE").
     * Utilisé pour grouper les types de relations dans l'interface utilisateur.</p>
     */
    @Column(name = "category", nullable = false)
    private String category;

    /**
     * Statut d'activation du type de relation.
     *
     * <p>Indique si ce type de relation est actuellement disponible dans les listes
     * déroulantes. Permet de désactiver temporairement certains types
     * sans les supprimer de la base de données.</p>
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Ordre d'affichage dans les listes.
     *
     * <p>Numéro utilisé pour trier les types de relations dans les listes
     * déroulantes. Les types avec un ordre plus petit apparaissent en premier.</p>
     */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
}
