package it.vistafamiglia.messaging.dto;

import java.util.UUID;

/**
 * DTO pour créer un nouveau message
 */
public record CreateMessageRequest(
    UUID conversationId,
    String content
) {}

