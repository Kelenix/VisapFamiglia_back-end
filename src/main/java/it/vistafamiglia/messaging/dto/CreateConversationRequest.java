package it.vistafamiglia.messaging.dto;

/**
 * DTO pour créer une nouvelle conversation
 */
public record CreateConversationRequest(
    Long recipientId,
    String subject,
    String initialMessage
) {}

