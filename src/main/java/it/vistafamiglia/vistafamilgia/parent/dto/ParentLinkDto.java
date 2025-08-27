package it.vistafamiglia.vistafamilgia.parent.dto;

import it.vistafamiglia.vistafamilgia.parent.entity.VerificationStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ParentLinkDto(
        /** Identifiant unique du lien de parenté */
        UUID id,

        /** Identifiant de l'utilisateur parent dans la relation */
        UUID parentId,

        /** Identifiant de l'utilisateur enfant (étudiant) dans la relation */
        UUID childId,

        /** Statut actuel de vérification du lien (PENDING, VERIFIED, REJECTED) */
        VerificationStatus status,

        /** Date et heure de vérification du lien (null si non vérifié) */
        OffsetDateTime verifiedAt
) {
}
