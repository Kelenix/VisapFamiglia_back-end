package it.vistafamiglia.guarent.entity;

import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entité représentant l'assignation d'un garant à un dossier de visa dans le système VisApp Famiglia.
 *
 * <p>Cette classe encapsule la relation entre un garant (utilisateur responsable financièrement
 * ou moralement) et un dossier de visa spécifique. Elle gère le processus d'assignation,
 * d'acceptation et de finalisation de l'engagement du garant dans le processus de visa.</p>
 *
 * <p>L'assignation de garant est un élément crucial du système car elle :
 * <ul>
 *   <li>Établit la responsabilité financière et morale sur un dossier</li>
 *   <li>Gère les engagements des garants dans le processus de visa</li>
 *   <li>Contrôle l'accès aux informations du dossier par le garant</li>
 *   <li>Supporte le workflow de validation et d'approbation</li>
 *   <li>Maintient la traçabilité des engagements et des décisions</li>
 * </ul></p>
 *
 * <p>La classe utilise Lombok pour réduire le code boilerplate et inclut
 * des valeurs par défaut appropriées pour les champs critiques comme le statut
 * et le timestamp d'assignation. Elle utilise également {@code OffsetDateTime}
 * pour une gestion précise des fuseaux horaires.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 * @see User
 * @see AssignmentStatus
 */
@Entity
@Table(name = "guarantor_assignments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuarantAssignment {

    /**
     * Identifiant unique de l'assignation de garant.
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
     * Relation avec le dossier de visa auquel le garant est assigné.
     *
     * <p>Cette relation {@code @ManyToOne} identifie le dossier de visa
     * spécifique pour lequel le garant est responsable. La relation est
     * obligatoire ({@code optional = false}), garantissant qu'une assignation
     * de garant a toujours un dossier de visa valide associé.</p>
     *
     * <p>Cette association permet de :
     * <ul>
     *   <li>Identifier le dossier de visa concerné par l'engagement</li>
     *   <li>Gérer les permissions d'accès du garant au dossier</li>
     *   <li>Maintenir la cohérence des assignations par dossier</li>
     *   <li>Supporter les fonctionnalités de suivi et de reporting</li>
     * </ul></p>
     *
     * <p>Un dossier de visa peut avoir plusieurs garants assignés selon
     * les exigences du pays de destination et le type de visa demandé.</p>
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "dossier_id", nullable = false)
    private VisaDossier dossier;

    /**
     * Relation avec l'utilisateur garant dans l'assignation.
     *
     * <p>Cette relation {@code @ManyToOne} identifie l'utilisateur qui
     * joue le rôle de garant pour le dossier de visa. La relation est
     * obligatoire ({@code optional = false}), garantissant qu'une assignation
     * de garant a toujours un utilisateur garant valide.</p>
     *
     * <p>Cette association permet de :
     * <ul>
     *   <li>Identifier le garant responsable de l'engagement</li>
     *   <li>Gérer les permissions d'accès du garant aux informations</li>
     *   <li>Maintenir la traçabilité des actions du garant</li>
     *   <li>Supporter les notifications et communications appropriées</li>
     * </ul></p>
     *
     * <p>L'utilisateur garant doit avoir les qualifications et la capacité
     * financière appropriées pour assumer cette responsabilité.</p>
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "guarantor_id", nullable = false)
    private User guarant;

    /**
     * Statut actuel de l'assignation de garant.
     *
     * <p>Ce champ énuméré indique l'état actuel de l'assignation dans le
     * workflow d'engagement. Le statut par défaut est ASSIGNED, indiquant
     * qu'une nouvelle assignation est en attente de réponse du garant.</p>
     *
     * <p>Les transitions de statut suivent un workflow métier strict :
     * <ul>
     *   <li>ASSIGNED → ACCEPTED/REJECTED : Décision du garant</li>
     *   <li>ACCEPTED → COMPLETED : Finalisation de l'engagement</li>
     *   <li>REJECTED : Fin de l'assignation (statut final)</li>
     * </ul></p>
     *
     * <p>L'énumération est stockée comme STRING en base de données pour
     * faciliter la lisibilité et la maintenance. Seuls les assignations
     * avec le statut ACCEPTED permettent un accès complet du garant au dossier.</p>
     */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;

    /**
     * Date et heure d'assignation du garant au dossier.
     *
     * <p>Ce champ enregistre le moment exact où un garant a été assigné
     * à un dossier de visa par un agent ou administrateur VisApp. Il est
     * automatiquement défini lors de la création de l'assignation.</p>
     *
     * <p>Cette information est utilisée pour :
     * <ul>
     *   <li>Traçabilité des assignations de garant</li>
     *   <li>Calcul des délais de réponse des garants</li>
     *   <li>Gestion des priorités selon l'ordre d'assignation</li>
     *   <li>Audit et conformité réglementaire</li>
     *   <li>Métriques de performance du processus d'assignation</li>
     * </ul></p>
     *
     * <p>L'utilisation de {@code OffsetDateTime} permet de gérer précisément
     * les fuseaux horaires, ce qui est important pour un système international
     * comme VisApp Famiglia où les garants peuvent être dans différents pays.</p>
     */
    @Column(name = "assigned_at")
    @Builder.Default
    private OffsetDateTime assignedAt = OffsetDateTime.now();

}
