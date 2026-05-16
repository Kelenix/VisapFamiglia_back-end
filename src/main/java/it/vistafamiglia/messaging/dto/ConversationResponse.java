package it.vistafamiglia.messaging.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO pour la réponse d'une conversation
 */
public record ConversationResponse(
    UUID id,
    UUID participant1Id,
    String participant1Email,
    String participant1Name,
    UUID participant2Id,
    String participant2Email,
    String participant2Name,
    String subject,
    Long unreadCount,
    Instant lastMessageAt,
    String lastMessagePreview,
    Boolean archived,
    Instant createdAt,
    Instant updatedAt
) {}

