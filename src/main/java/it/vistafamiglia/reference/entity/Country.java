package it.vistafamiglia.reference.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entité représentant un pays dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les informations essentielles d'un pays
 * utilisées dans les formulaires et les validations. Elle inclut
 * le code ISO, le nom du pays, la région et le statut d'activation.</p>
 *
 * <p>Le pays peut être utilisé pour :
 * <ul>
 *   <li>Pays de naissance des utilisateurs</li>
 *   <li>Pays de résidence</li>
 *   <li>Pays de dépôt de visa</li>
 *   <li>Pays d'origine des institutions</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "countries")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Country {

    /**
     * Identifiant unique du pays.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code ISO 3166-1 alpha-2 du pays.
     *
     * <p>Code à deux lettres standardisé internationalement
     * (ex: "FR" pour France, "IT" pour Italie, "CM" pour Cameroun).
     * Utilisé pour les validations et l'intégration avec d'autres systèmes.</p>
     */
    @Column(name = "code", unique = true, nullable = false, length = 2)
    private String code;

    /**
     * Nom du pays en français.
     *
     * <p>Nom complet du pays tel qu'il apparaît dans les listes déroulantes
     * et les interfaces utilisateur (ex: "France", "Italie", "Cameroun").</p>
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Région géographique du pays.
     *
     * <p>Région ou continent auquel appartient le pays
     * (ex: "Europe", "Afrique", "Amérique du Nord").
     * Utilisé pour le filtrage et l'organisation des listes.</p>
     */
    @Column(name = "region")
    private String region;

    /**
     * Statut d'activation du pays.
     *
     * <p>Indique si le pays est actuellement disponible dans les listes
     * déroulantes. Permet de désactiver temporairement certains pays
     * sans les supprimer de la base de données.</p>
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Ordre d'affichage du pays dans les listes.
     *
     * <p>Numéro utilisé pour trier les pays dans les listes déroulantes.
     * Les pays avec un ordre plus petit apparaissent en premier.</p>
     */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
}
