package it.vistafamiglia.reference.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entité représentant un niveau d'éducation dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les informations sur les différents niveaux
 * d'éducation reconnus par le système. Elle est utilisée pour catégoriser
 * le niveau d'études actuel des étudiants et déterminer les exigences
 * académiques appropriées.</p>
 *
 * <p>Les niveaux d'éducation sont utilisés pour :
 * <ul>
 *   <li>Formulaires d'inscription des étudiants</li>
 *   <li>Évaluation des profils académiques</li>
 *   <li>Détermination des exigences de visa</li>
 *   <li>Génération de rapports et statistiques</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "education_levels")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationLevel {

    /**
     * Identifiant unique du niveau d'éducation.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code unique du niveau d'éducation.
     *
     * <p>Code court et standardisé pour identifier le niveau
     * (ex: "BAC", "LICENCE", "MASTER", "DOCTORAT").
     * Utilisé pour les validations et l'intégration avec d'autres systèmes.</p>
     */
    @Column(name = "code", unique = true, nullable = false)
    private String code;

    /**
     * Nom du niveau d'éducation.
     *
     * <p>Nom descriptif du niveau tel qu'il apparaît dans les listes
     * déroulantes (ex: "Baccalauréat", "Licence", "Master", "Doctorat").</p>
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Description du niveau d'éducation.
     *
     * <p>Description détaillée du niveau, incluant les informations
     * sur la durée d'études et les prérequis.</p>
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Niveau hiérarchique du diplôme.
     *
     * <p>Numéro indiquant le niveau hiérarchique du diplôme
     * (ex: 1 pour Baccalauréat, 2 pour Licence, 3 pour Master, 4 pour Doctorat).
     * Utilisé pour les comparaisons et le tri.</p>
     */
    @Column(name = "level_order", nullable = false)
    private Integer levelOrder;

    /**
     * Statut d'activation du niveau d'éducation.
     *
     * <p>Indique si ce niveau est actuellement disponible dans les listes
     * déroulantes. Permet de désactiver temporairement certains niveaux
     * sans les supprimer de la base de données.</p>
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Ordre d'affichage dans les listes.
     *
     * <p>Numéro utilisé pour trier les niveaux d'éducation dans les listes
     * déroulantes. Les niveaux avec un ordre plus petit apparaissent en premier.</p>
     */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
}
