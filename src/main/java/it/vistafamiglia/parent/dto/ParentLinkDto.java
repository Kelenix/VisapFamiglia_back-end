package it.vistafamiglia.parent.dto;

import it.vistafamiglia.parent.entity.VerificationStatus;

import java.time.OffsetDateTime;

public record ParentLinkDto(
        /** Identifiant unique du lien de parenté */
        Long id,

        /** Identifiant de l'utilisateur parent dans la relation */
        Long parentId,

        /** Identifiant de l'utilisateur enfant (étudiant) dans la relation */
        Long childId,

        /** Statut actuel de vérification du lien (PENDING, VERIFIED, REJECTED) */
        VerificationStatus status,

        /** Date et heure de vérification du lien (null si non vérifié) */
        OffsetDateTime verifiedAt
) {
}
