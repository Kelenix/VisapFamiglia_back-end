package it.vistafamiglia.messaging.dto;

import java.time.Instant;

/**
 * DTO pour la liste des conversations
 */
public record ConversationSummary(
    Long id,
    Long otherParticipantId,
    String otherParticipantEmail,
    String otherParticipantName,
    String subject,
    Long unreadCount,
    Instant lastMessageAt,
    String lastMessagePreview,
    Boolean archived,
    Instant updatedAt
) {}

