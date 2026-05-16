package it.vistafamiglia.messaging.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO pour la liste des conversations
 */
public record ConversationSummary(
    UUID id,
    UUID otherParticipantId,
    String otherParticipantEmail,
    String otherParticipantName,
    String subject,
    Long unreadCount,
    Instant lastMessageAt,
    String lastMessagePreview,
    Boolean archived,
    Instant updatedAt
) {}

