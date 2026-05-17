package it.vistafamiglia.messaging.controller;

import it.vistafamiglia.messaging.dto.*;
import it.vistafamiglia.messaging.service.MessagingService;
import it.vistafamiglia.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/messaging")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Messagerie", description = "API pour la messagerie privée entre utilisateurs")
public class MessagingController {
    
    private final MessagingService messagingService;
    
    /**
     * Crée une nouvelle conversation
     */
    @PostMapping("/conversations")
    @Operation(summary = "Créer une conversation", description = "Crée une nouvelle conversation avec un autre utilisateur")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<?> createConversation(
            @AuthenticationPrincipal User currentUser,
            @RequestBody CreateConversationRequest request) {
        try {
            ConversationResponse conversation = messagingService.createConversation(currentUser, request);
            return ResponseEntity.ok(conversation);
        } catch (IllegalArgumentException e) {
            log.error("Erreur lors de la création de la conversation : {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Erreur lors de la création de la conversation",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            log.error("Erreur inattendue lors de la création de la conversation", e);
            return ResponseEntity.status(500).body(Map.of(
                "error", "Erreur lors de la création de la conversation",
                "message", "Une erreur inattendue s'est produite"
            ));
        }
    }
    
    /**
     * Récupère toutes les conversations de l'utilisateur connecté
     */
    @GetMapping("/conversations")
    @Operation(summary = "Liste des conversations", description = "Récupère toutes les conversations de l'utilisateur connecté")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<List<ConversationSummary>> getUserConversations(@AuthenticationPrincipal User currentUser) {
        try {
            List<ConversationSummary> conversations = messagingService.getUserConversations(currentUser);
            return ResponseEntity.ok(conversations != null ? conversations : List.of());
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des conversations", e);
            return ResponseEntity.ok(List.of()); // Retourner une liste vide plutôt qu'une erreur
        }
    }
    
    /**
     * Récupère une conversation spécifique
     */
    @GetMapping("/conversations/{conversationId}")
    @Operation(summary = "Détails d'une conversation", description = "Récupère les détails d'une conversation spécifique")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<ConversationResponse> getConversation(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID conversationId) {
        try {
            ConversationResponse conversation = messagingService.getConversation(currentUser, conversationId);
            return ResponseEntity.ok(conversation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Récupère tous les messages d'une conversation
     */
    @GetMapping("/conversations/{conversationId}/messages")
    @Operation(summary = "Messages d'une conversation", description = "Récupère tous les messages d'une conversation")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<List<MessageResponse>> getConversationMessages(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID conversationId) {
        try {
            List<MessageResponse> messages = messagingService.getConversationMessages(currentUser, conversationId);
            return ResponseEntity.ok(messages);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Envoie un message dans une conversation
     */
    @PostMapping("/conversations/{conversationId}/messages")
    @Operation(summary = "Envoyer un message", description = "Envoie un nouveau message dans une conversation")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<MessageResponse> sendMessage(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID conversationId,
            @RequestBody CreateMessageRequest request) {
        try {
            MessageResponse message = messagingService.sendMessage(currentUser, conversationId, request);
            return ResponseEntity.ok(message);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Marque une conversation comme lue
     */
    @PutMapping("/conversations/{conversationId}/read")
    @Operation(summary = "Marquer comme lu", description = "Marque tous les messages d'une conversation comme lus")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<Map<String, String>> markAsRead(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID conversationId) {
        try {
            messagingService.markConversationAsRead(currentUser, conversationId);
            return ResponseEntity.ok(Map.of("message", "Conversation marquée comme lue"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Archive une conversation
     */
    @PutMapping("/conversations/{conversationId}/archive")
    @Operation(summary = "Archiver une conversation", description = "Archive une conversation")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<Map<String, String>> archiveConversation(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID conversationId) {
        try {
            messagingService.archiveConversation(currentUser, conversationId);
            return ResponseEntity.ok(Map.of("message", "Conversation archivée"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Récupère le nombre de conversations non lues
     */
    @GetMapping("/conversations/unread/count")
    @Operation(summary = "Nombre de conversations non lues", description = "Récupère le nombre de conversations avec des messages non lus")
    @PreAuthorize("hasAnyRole('ROLE_ETUDIANT', 'ROLE_AGENT', 'ROLE_ADMIN', 'ROLE_GARANT')")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@AuthenticationPrincipal User currentUser) {
        try {
            Long count = messagingService.getUnreadConversationsCount(currentUser);
            return ResponseEntity.ok(Map.of("unreadCount", count != null ? count : 0L));
        } catch (Exception e) {
            log.error("Erreur lors du comptage des conversations non lues", e);
            return ResponseEntity.ok(Map.of("unreadCount", 0L));
        }
    }
}

