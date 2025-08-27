package it.vistafamiglia.vistafamilgia.guarent.dto;

import it.vistafamiglia.vistafamilgia.guarent.entity.AssignmentStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO (Data Transfer Object) pour la réponse des informations d'assignation de garant.
 *
 * <p>Cette classe record représente les informations essentielles d'une assignation
 * de garant transmises aux clients de l'API. Elle encapsule les métadonnées
 * publiques de l'assignation sans exposer les informations sensibles ou internes
 * des entités User et VisaDossier associées.</p>
 *
 * <p>Le record est immutable par défaut, garantissant la sécurité des données
 * lors de la transmission entre composants. Il inclut uniquement les informations
 * nécessaires pour l'affichage et la gestion des assignations de garant côté client.</p>
 *
 * <p>Cette classe est utilisée principalement pour :
 * <ul>
 *   <li>Les réponses de création d'assignation de garant</li>
 *   <li>Les réponses de mise à jour du statut d'assignation</li>
 *   <li>Les listes d'assignations dans les tableaux de bord</li>
 *   <li>La sérialisation JSON pour les réponses API</li>
 *   <li>Le suivi des statuts d'engagement des garants</li>
 * </ul></p>
 *
 * <p>Les informations sensibles comme les détails complets des utilisateurs,
 * les informations personnelles du garant, les détails du dossier de visa
 * ou les métadonnées internes ne sont pas exposées via cette réponse
 * pour des raisons de sécurité et de confidentialité.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see it.vistafamiglia.vistafamilgia.guarent.entity.GuarantAssignment
 * @see AssignmentStatus
 */
public record GuarantAssigmentDto(

        /** Identifiant unique de l'assignation de garant */
        UUID id,

        /** Identifiant du dossier de visa auquel le garant est assigné */
        UUID dossierId,

        /** Identifiant de l'utilisateur garant assigné */
        UUID guarantId,

        /** Statut actuel de l'assignation (ASSIGNED, ACCEPTED, REJECTED, COMPLETED) */
        AssignmentStatus status,

        /** Date et heure d'assignation du garant au dossier */
        OffsetDateTime assignedAt
) {
}
