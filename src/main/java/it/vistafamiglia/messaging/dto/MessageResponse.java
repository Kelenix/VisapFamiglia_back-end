package it.vistafamiglia.messaging.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO pour la réponse d'un message
 */
public record MessageResponse(
    UUID id,
    UUID conversationId,
    UUID senderId,
    String senderEmail,
    String senderName,
    String content,
    Boolean isRead,
    Instant readAt,
    Instant createdAt
) {}

