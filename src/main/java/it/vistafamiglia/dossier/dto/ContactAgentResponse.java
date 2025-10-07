package it.vistafamiglia.dossier.dto;

import java.time.Instant;

/**
 * DTO pour la réponse de contact avec un agent Visa.
 *
 * <p>Cette classe représente la réponse générée après une demande de contact
 * avec un agent Visa. Elle inclut les informations de confirmation et
 * les détails du ticket ou de la demande créée.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
public record ContactAgentResponse(
        /** Identifiant unique de la demande de contact */
        String requestId,

        /** Message de confirmation */
        String message,

        /** Statut de la demande (PENDING, ASSIGNED, IN_PROGRESS, RESOLVED) */
        String status,

        /** Type de contact utilisé pour la réponse */
        String contactType,

        /** Date et heure de création de la demande */
        Instant createdAt,

        /** Temps de réponse estimé en heures */
        Integer estimatedResponseTimeHours,

        /** Informations de contact de l'agent assigné (si disponible) */
        AgentContactInfo agentContact
) {
    /**
     * Informations de contact de l'agent assigné.
     */
    public record AgentContactInfo(
            /** Nom de l'agent */
            String name,

            /** Email de l'agent */
            String email,

            /** Téléphone de l'agent */
            String phone,

            /** Spécialité de l'agent */
            String specialty
    ) {}
}
