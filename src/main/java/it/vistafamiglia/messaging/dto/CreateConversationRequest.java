package it.vistafamiglia.messaging.dto;

import java.util.UUID;

/**
 * DTO pour créer une nouvelle conversation
 */
public record CreateConversationRequest(
    UUID recipientId,
    String subject,
    String initialMessage
) {}

