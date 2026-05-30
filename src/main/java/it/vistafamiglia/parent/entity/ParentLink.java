package it.vistafamiglia.parent.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Entité représentant un lien de parenté entre un utilisateur parent et un utilisateur enfant.
 *
 * <p>Cette classe encapsule la relation familiale entre un parent et un enfant (étudiant)
 * dans le système VisApp Famiglia. Elle gère le processus de vérification et d'approbation
 * des liens de parenté, permettant aux parents d'accéder aux informations appropriées
 * de leurs enfants une fois la relation vérifiée.</p>
 *
 * <p>Le lien de parenté est un élément crucial du système car il :
 * <ul>
 *   <li>Établit les relations familiales officielles</li>
 *   <li>Contrôle l'accès aux informations des étudiants mineurs</li>
 *   <li>Gère les permissions d'accès aux fonctionnalités parentales</li>
 *   <li>Supporte le workflow de vérification et d'approbation</li>
 *   <li>Maintient la traçabilité des décisions de vérification</li>
 * </ul></p>
 *
 * <p>La classe utilise Lombok pour réduire le code boilerplate et inclut
 * des valeurs par défaut appropriées pour les champs critiques comme le statut
 * de vérification. Elle utilise également {@code OffsetDateTime} pour une
 * gestion précise des fuseaux horaires dans les timestamps de vérification.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see User
 * @see VerificationStatus
 */
@Entity
@Table(name = "parent_links")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentLink {

    /**
     * Identifiant unique du lien de parenté.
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
     * Relation avec l'utilisateur parent dans la liaison familiale.
     * <p>
     * le parent one peut avoir plusieurs etudiants
     *
     * <p>Cette relation {@code @ManyToOne} identifie l'utilisateur qui
     * joue le rôle de parent dans la relation familiale. La relation est
     * obligatoire ({@code optional = false}), garantissant qu'un lien
     * de parenté a toujours un parent valide.</p>
     *
     * <p>Cette association permet de :
     * <ul>
     *   <li>Gérer les permissions d'accès aux informations de l'enfant</li>
     *   <li>Contrôler l'accès aux fonctionnalités parentales</li>
     *   <li>Maintenir la traçabilité des actions parentales</li>
     *   <li>Supporter les notifications et communications appropriées</li>
     * </ul></p>
     *
     * <p>L'utilisateur parent doit avoir le rôle PARENT dans le système
     * pour pouvoir établir des liens de parenté.</p>
     */

    @ManyToOne(optional = false)
    private User parent;

    /**
     * Relation avec l'utilisateur enfant (étudiant) dans la liaison familiale.
     *
     * <p>Cette relation {@code @ManyToOne} identifie l'utilisateur qui
     * joue le rôle d'enfant dans la relation familiale. La relation est
     * obligatoire ({@code optional = false}), garantissant qu'un lien
     * de parenté a toujours un enfant valide.</p>
     *
     * <p>Cette association permet de :
     * <ul>
     *   <li>Identifier les étudiants liés à des parents</li>
     *   <li>Gérer l'accès aux informations de l'étudiant par le parent</li>
     *   <li>Supporter les fonctionnalités de suivi parental</li>
     *   <li>Maintenir la cohérence des relations familiales</li>
     * </ul></p>
     *
     * <p>L'utilisateur enfant doit avoir le rôle ETUDIANT dans le système
     * pour pouvoir être lié à un parent.</p>
     */
    @ManyToOne
    private User child;

    /**
     * Statut de vérification du lien de parenté.
     *
     * <p>Ce champ énuméré indique l'état actuel de la vérification
     * du lien de parenté. Le statut par défaut est PENDING, indiquant
     * qu'une nouvelle demande de liaison est en attente de vérification.</p>
     *
     * <p>Les transitions de statut suivent un workflow métier strict :
     * <ul>
     *   <li>PENDING : Demande initiale en attente de vérification</li>
     *   <li>VERIFIED : Liaison approuvée par un agent ou administrateur</li>
     *   <li>REJECTED : Liaison rejetée lors de la vérification</li>
     * </ul></p>
     *
     * <p>L'énumération est stockée comme STRING en base de données pour
     * faciliter la lisibilité et la maintenance. Seuls les liens VERIFIED
     * permettent un accès parental complet aux informations de l'enfant.</p>
     */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private VerificationStatus status = VerificationStatus.PENDING;

    /**
     * Date et heure de vérification du lien de parenté.
     *
     * <p>Ce champ enregistre le moment exact où un agent ou administrateur
     * a vérifié et approuvé/rejeté le lien de parenté. Il est initialement
     * {@code null} et est défini automatiquement lors de la vérification.</p>
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Traçabilité des décisions de vérification</li>
     *   <li>Calcul des délais de traitement des demandes</li>
     *   <li>Audit et conformité réglementaire</li>
     *   <li>Métriques de performance du processus de vérification</li>
     * </ul></p>
     *
     * <p>L'utilisation de {@code OffsetDateTime} permet de gérer précisément
     * les fuseaux horaires, ce qui est important pour un système international
     * comme VisApp Famiglia.</p>
     */
    private OffsetDateTime verifiedAt;

    /**
     * Type de relation déclarée par le parent au moment de la demande de liaison.
     * <p>Valeurs typiques côté front : PARENT, TUTOR, GUARDIAN, FAMILY_MEMBER.
     * Nullable pour compatibilité avec les liens créés avant l'introduction du champ.</p>
     */
    @Column(name = "relationship_type")
    private String relationship;

    /**
     * Message optionnel laissé par le parent lors de la demande de liaison.
     * <p>Utile pour aider l'agent à vérifier la légitimité du lien.
     * Nullable, max 1000 caractères pour éviter les abus.</p>
     */
    @Column(name = "request_message", length = 1000)
    private String message;
}
