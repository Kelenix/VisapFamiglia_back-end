package it.vistafamiglia.reference.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entité représentant un type de certificat de langue dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule les informations sur les différents types de certificats
 * linguistiques reconnus par le système. Elle inclut le code, le nom, la langue
 * et les niveaux disponibles pour chaque type de certificat.</p>
 *
 * <p>Les types de certificats sont utilisés pour :
 * <ul>
 *   <li>Validation des certificats soumis par les étudiants</li>
 *   <li>Listes déroulantes dans les formulaires</li>
 *   <li>Vérification des exigences linguistiques</li>
 *   <li>Génération de rapports et statistiques</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "language_certificate_types")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LanguageCertificateType {

    /**
     * Identifiant unique du type de certificat.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Code unique du type de certificat.
     *
     * <p>Code court et standardisé pour identifier le type de certificat
     * (ex: "DELF", "DALF", "TOEFL", "IELTS", "CELI", "CILS").
     * Utilisé pour les validations et l'intégration avec d'autres systèmes.</p>
     */
    @Column(name = "code", unique = true, nullable = false)
    private String code;

    /**
     * Nom complet du type de certificat.
     *
     * <p>Nom descriptif du certificat tel qu'il apparaît dans les listes
     * déroulantes (ex: "Diplôme d'Études en Langue Française",
     * "Test of English as a Foreign Language").</p>
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Langue du certificat.
     *
     * <p>Langue testée par ce type de certificat
     * (ex: "Français", "Anglais", "Italien").
     * Utilisé pour filtrer les certificats par langue.</p>
     */
    @Column(name = "language", nullable = false)
    private String language;

    /**
     * Description du certificat.
     *
     * <p>Description détaillée du certificat, incluant les informations
     * sur l'organisme émetteur et les spécificités du test.</p>
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Niveaux disponibles pour ce type de certificat.
     *
     * <p>Liste des niveaux disponibles séparés par des virgules
     * (ex: "A1,A2,B1,B2,C1,C2" pour DELF/DALF,
     * "Beginner,Intermediate,Advanced" pour certains tests).</p>
     */
    @Column(name = "available_levels")
    private String availableLevels;

    /**
     * Statut d'activation du type de certificat.
     *
     * <p>Indique si ce type de certificat est actuellement accepté
     * dans le système. Permet de désactiver temporairement certains
     * types sans les supprimer de la base de données.</p>
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Ordre d'affichage dans les listes.
     *
     * <p>Numéro utilisé pour trier les types de certificats dans les listes
     * déroulantes. Les types avec un ordre plus petit apparaissent en premier.</p>
     */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
}
