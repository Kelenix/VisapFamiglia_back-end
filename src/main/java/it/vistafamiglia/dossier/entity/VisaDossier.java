package it.vistafamiglia.dossier.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant un dossier de visa dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule toutes les informations nécessaires pour gérer
 * une demande de visa complète. Elle maintient les relations avec l'utilisateur
 * propriétaire et suit l'état du dossier tout au long de son cycle de vie.</p>
 *
 * <p>Le dossier de visa est l'élément central du système, regroupant :
 * <ul>
 *   <li>Les informations de base de la demande (pays de destination)</li>
 *   <li>Le statut actuel du traitement</li>
 *   <li>Les relations avec les utilisateurs</li>
 *   <li>Les métadonnées de création et de mise à jour</li>
 * </ul></p>
 *
 * <p>La classe utilise Lombok pour réduire le code boilerplate et inclut
 * des valeurs par défaut appropriées pour les champs critiques comme le statut
 * et les timestamps.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see User
 * @see DossierStatus
 */
@Entity
@Table(name = "visa_dossiers", indexes = {
    @jakarta.persistence.Index(name = "idx_dossiers_owner",  columnList = "user_id"),
    @jakarta.persistence.Index(name = "idx_dossiers_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisaDossier {

    /**
     * Identifiant unique du dossier de visa.
     *
     * <p>Généré automatiquement en utilisant la stratégie UUID pour garantir
     * l'unicité globale et éviter les conflits lors de la réplication de données.</p>
     *
     * <p>La colonne est définie comme BINARY(16) pour optimiser le stockage
     * et les performances des requêtes sur les bases de données MySQL.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Relation avec l'utilisateur propriétaire du dossier.
     *
     * <p>Cette relation {@code @ManyToOne} identifie l'utilisateur qui a créé
     * et qui possède le dossier de visa. La relation est obligatoire
     * ({@code optional = false}), garantissant qu'un dossier a toujours
     * un propriétaire valide.</p>
     *
     * <p>Cette association permet de :
     * <ul>
     *   <li>Gérer les permissions d'accès au dossier</li>
     *   <li>Associer les documents et informations du profil</li>
     *   <li>Envoyer des notifications appropriées</li>
     *   <li>Maintenir la traçabilité des actions</li>
     * </ul></p>
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    /**
     * Numéro unique du dossier de visa.
     *
     * <p>Ce champ permet d'identifier facilement le dossier dans le système
     * et de le référencer dans les communications avec l'utilisateur et
     * les agents VisApp.</p>
     *
     * <p>Le numéro de dossier est généralement généré automatiquement
     * selon un format spécifique (ex: VF-2025-001, VF-2025-002).</p>
     */
    @Column(name = "dossier_number")
    private String dossierNumber;

    /**
     * Statut actuel du dossier de visa.
     *
     * <p>Ce champ énuméré indique l'état actuel du dossier dans le workflow
     * de traitement. Le statut par défaut est DRAFT, indiquant qu'un nouveau
     * dossier est en cours de préparation.</p>
     *
     * <p>Les transitions de statut suivent un workflow métier strict :
     * <ul>
     *   <li>DRAFT → SUBMITTED : Soumission par l'utilisateur</li>
     *   <li>SUBMITTED → IN_REVIEW : Assignation à un agent</li>
     *   <li>IN_REVIEW → APPROVED/REJECTED : Décision finale</li>
     * </ul></p>
     *
     * <p>L'énumération est stockée comme STRING en base de données pour
     * faciliter la lisibilité et la maintenance.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private DossierStatus dossierStatus = DossierStatus.DRAFT;

    /**
     * Date et heure de création du dossier.
     *
     * <p>Ce champ enregistre le moment exact où le dossier a été créé
     * dans le système. Il est automatiquement défini lors de la création
     * et ne peut pas être modifié.</p>
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Calculer l'ancienneté du dossier</li>
     *   <li>Gérer les priorités selon l'ordre de création</li>
     *   <li>Fournir des métriques de performance</li>
     *   <li>Respecter les engagements de délai de traitement</li>
     * </ul></p>
     */
    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Date et heure de dernière modification du dossier.
     *
     * <p>Ce champ enregistre le moment de la dernière modification
     * du dossier, permettant de suivre l'historique des changements
     * et de maintenir la traçabilité des actions.</p>
     *
     * <p>La valeur est automatiquement mise à jour à chaque modification
     * du dossier, garantissant une traçabilité complète des actions.</p>
     */
    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    /**
     * Date et heure de soumission du dossier.
     *
     * <p>Ce champ enregistre le moment exact où le dossier a été soumis
     * pour traitement. Il est défini lors de la transition du statut
     * de DRAFT à SUBMITTED et reste inchangé par la suite.</p>
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Calculer les délais de traitement</li>
     *   <li>Gérer les priorités selon l'ordre de soumission</li>
     *   <li>Fournir des métriques de performance</li>
     *   <li>Respecter les engagements de délai de traitement</li>
     * </ul></p>
     */
    @Column(name = "submitted_at")
    private Instant submittedAt;

    /**
     * Pays de destination pour le visa demandé.
     *
     * <p>Ce champ spécifie le pays où l'utilisateur souhaite obtenir un visa.
     * Cette information est cruciale car elle détermine :</p>
     * <ul>
     *   <li>Les exigences spécifiques du pays de destination</li>
     *   <li>Les procédures administratives applicables</li>
     *   <li>Les délais de traitement typiques</li>
     *   <li>Les exigences linguistiques et culturelles</li>
     *   <li>Les types de documents requis</li>
     * </ul>
     *
     * <p>La validation {@code @NotBlank} dans le DTO garantit que cette
     * valeur est toujours fournie lors de la création du dossier.</p>
     */
    @Column(name = "visa_country")
    private String visaCountry;

    /**
     * Raison du rejet du dossier (si applicable).
     *
     * <p>Ce champ stocke la raison détaillée du rejet d'un dossier par un administrateur.
     * Il est utilisé pour fournir un feedback constructif à l'utilisateur et l'aider
     * à comprendre pourquoi sa demande a été rejetée.</p>
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Informer l'utilisateur de la raison du rejet</li>
     *   <li>L'aider à corriger les problèmes identifiés</li>
     *   <li>Améliorer la qualité des futures demandes</li>
     *   <li>Fournir de la transparence dans le processus</li>
     * </ul></p>
     *
     * <p>Le champ est {@code null} pour les dossiers non rejetés et contient
     * une description textuelle pour les dossiers rejetés.</p>
     */
    @Column(name = "rejection_reason")
    private String rejectionReason;

    /**
     * Agent assigné au dossier pour le traitement.
     *
     * <p>Ce champ établit une relation avec l'agent VisApp responsable du traitement
     * de ce dossier. Il permet de :</p>
     * <ul>
     *   <li>Assigner des dossiers spécifiques à des agents</li>
     *   <li>Limiter la visibilité des dossiers aux agents assignés</li>
     *   <li>Suivre la charge de travail de chaque agent</li>
     *   <li>Assurer la traçabilité des actions sur le dossier</li>
     * </ul>
     *
     * <p>Le champ est {@code null} pour les dossiers non encore assignés et contient
     * une référence vers l'agent responsable une fois l'assignation effectuée.</p>
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    @Builder.Default
    @Column(name = "archived", nullable = false, columnDefinition = "boolean not null default false")
    private Boolean archived = false;

    @Column(name = "archived_at")
    private java.time.Instant archivedAt;
}
