package it.vistafamiglia.messaging.dto;

/**
 * DTO pour créer un nouveau message
 */
public record CreateMessageRequest(
    Long conversationId,
    String content
) {}

