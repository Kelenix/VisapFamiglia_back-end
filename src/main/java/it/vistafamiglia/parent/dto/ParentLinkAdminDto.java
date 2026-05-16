package it.vistafamiglia.parent.dto;

import it.vistafamiglia.parent.entity.VerificationStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO enrichi pour l'administration des liens parent-enfant.
 * Contient les informations complètes du parent et de l'enfant pour l'affichage dans l'interface admin.
 */
public record ParentLinkAdminDto(
        /** Identifiant unique du lien de parenté */
        UUID id,

        /** Informations du parent */
        ParentInfo parent,

        /** Informations de l'enfant */
        ChildInfo child,

        /** Statut actuel de vérification du lien (PENDING, VERIFIED, REJECTED) */
        VerificationStatus status,

        /** Date et heure de vérification du lien (null si non vérifié) */
        OffsetDateTime verifiedAt
) {
    public record ParentInfo(
            UUID id,
            String firstName,
            String lastName,
            String email
    ) {}

    public record ChildInfo(
            UUID id,
            String firstName,
            String lastName,
            String email
    ) {}
}

