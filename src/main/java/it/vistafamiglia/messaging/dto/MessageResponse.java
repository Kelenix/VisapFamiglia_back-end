package it.vistafamiglia.messaging.dto;

import java.time.Instant;

/**
 * DTO pour la réponse d'un message
 */
public record MessageResponse(
    Long id,
    Long conversationId,
    Long senderId,
    String senderEmail,
    String senderName,
    String content,
    Boolean isRead,
    Instant readAt,
    Instant createdAt
) {}

