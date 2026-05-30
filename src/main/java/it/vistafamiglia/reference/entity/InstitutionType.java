package it.vistafamiglia.reference.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;


/**
 * Entité représentant un type d'institution dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les différents types d'institutions qui peuvent
 * s'inscrire sur la plateforme. Elle inclut les universités, écoles de langue,
 * agences de voyage, compagnies d'assurance, etc.</p>
 *
 * <p>Les types d'institutions sont utilisés pour :
 * <ul>
 *   <li>Formulaires d'inscription des institutions</li>
 *   <li>Catégorisation des partenaires</li>
 *   <li>Gestion des permissions spécifiques</li>
 *   <li>Génération de rapports et statistiques</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "institution_types")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionType {

    /**
     * Identifiant unique du type d'institution.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code unique du type d'institution.
     *
     * <p>Code court et standardisé pour identifier le type d'institution
     * (ex: "UNIVERSITE", "ECOLE_LANGUE", "AGENCE_VOYAGE", "ASSURANCE").
     * Utilisé pour les validations et l'intégration avec d'autres systèmes.</p>
     */
    @Column(name = "code", unique = true, nullable = false)
    private String code;

    /**
     * Nom du type d'institution.
     *
     * <p>Nom descriptif du type d'institution tel qu'il apparaît dans les listes
     * déroulantes (ex: "Université", "École de langue", "Agence de voyage").</p>
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Description du type d'institution.
     *
     * <p>Description détaillée du type d'institution, incluant les informations
     * sur les services fournis et les responsabilités.</p>
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Statut d'activation du type d'institution.
     *
     * <p>Indique si ce type d'institution est actuellement disponible dans les listes
     * déroulantes. Permet de désactiver temporairement certains types
     * sans les supprimer de la base de données.</p>
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Ordre d'affichage dans les listes.
     *
     * <p>Numéro utilisé pour trier les types d'institutions dans les listes
     * déroulantes. Les types avec un ordre plus petit apparaissent en premier.</p>
     */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    /**
     * URL de l'image du type d'institution.
     *
     * <p>Chemin vers l'image représentant le type d'institution.
     * Stocké dans le répertoire uploads/institution-types/</p>
     */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /**
     * URL du site web du type d'institution.
     *
     * <p>Lien vers le site web officiel du type d'institution.</p>
     */
    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    /**
     * Date de création du type d'institution.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Date de dernière mise à jour du type d'institution.
     */
    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
