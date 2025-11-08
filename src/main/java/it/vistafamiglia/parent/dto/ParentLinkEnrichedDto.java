package it.vistafamiglia.parent.dto;

import it.vistafamiglia.parent.entity.VerificationStatus;
import java.time.OffsetDateTime;

/**
 * DTO enrichi pour les parents avec les informations de l'enfant.
 * Utilisé pour afficher le nom de l'enfant dans l'interface parent.
 */
public record ParentLinkEnrichedDto(
        /** Identifiant unique du lien de parenté */
        Long id,
        
        /** Identifiant de l'utilisateur parent dans la relation */
        Long parentId,
        
        /** Identifiant de l'utilisateur enfant (étudiant) dans la relation */
        Long childId,
        
        /** Informations de l'enfant */
        ChildInfo child,
        
        /** Statut actuel de vérification du lien (PENDING, VERIFIED, REJECTED) */
        VerificationStatus status,
        
        /** Date et heure de vérification du lien (null si non vérifié) */
        OffsetDateTime verifiedAt
) {
    public record ChildInfo(
            Long id,
            String firstName,
            String lastName,
            String email
    ) {}
}

