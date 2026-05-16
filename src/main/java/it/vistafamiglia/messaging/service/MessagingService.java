package it.vistafamiglia.messaging.service;

import it.vistafamiglia.messaging.dto.*;
import it.vistafamiglia.messaging.entity.Conversation;
import it.vistafamiglia.messaging.entity.Message;
import it.vistafamiglia.messaging.repository.ConversationRepository;
import it.vistafamiglia.messaging.repository.MessageRepository;
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessagingService {
    
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final MessagingActivationService messagingActivationService;
    
    /**
     * Crée une nouvelle conversation entre deux utilisateurs
     */
    @Transactional
    public ConversationResponse createConversation(User currentUser, CreateConversationRequest request) {
        try {
            log.info("Création d'une conversation entre {} et {}", currentUser.getId(), request.recipientId());
            
            // Vérifier que l'étudiant a activé la messagerie
            if (currentUser.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
                if (!Boolean.TRUE.equals(currentUser.getMessagingActivated())) {
                    throw new IllegalArgumentException("Vous devez activer la messagerie avec un code d'activation avant de pouvoir créer une conversation");
                }
            }
            
            // Vérifier que le destinataire existe
            User recipient = userRepository.findById(request.recipientId())
                    .orElseThrow(() -> new IllegalArgumentException("Destinataire introuvable"));
            
            // Vérifier qu'on ne crée pas une conversation avec soi-même
            if (currentUser.getId().equals(recipient.getId())) {
                throw new IllegalArgumentException("Impossible de créer une conversation avec vous-même");
            }
            
            // Vérifier s'il existe déjà une conversation entre ces deux utilisateurs
            Optional<Conversation> existingConversation = conversationRepository.findConversationBetweenUsers(
                    currentUser.getId(), recipient.getId());
            
            Conversation conversation;
            if (existingConversation.isPresent()) {
                conversation = existingConversation.get();
                // Réactiver si archivée
                if (conversation.getArchived()) {
                    conversation.setArchived(false);
                    conversation = conversationRepository.save(conversation);
                }
            } else {
                // Créer une nouvelle conversation
                conversation = Conversation.builder()
                        .participant1(currentUser)
                        .participant2(recipient)
                        .subject(request.subject())
                        .archived(false)
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build();
                conversation = conversationRepository.save(conversation);
            }
            
            // Ajouter le message initial si fourni
            if (request.initialMessage() != null && !request.initialMessage().trim().isEmpty()) {
                try {
                    sendMessage(currentUser, conversation.getId(), new CreateMessageRequest(conversation.getId(), request.initialMessage()));
                } catch (Exception e) {
                    log.warn("Erreur lors de l'envoi du message initial : {}", e.getMessage());
                    // Ne pas faire échouer la création de conversation si le message initial échoue
                }
            }
            
            // Recharger la conversation avec les relations pour éviter les problèmes de lazy loading
            conversation = conversationRepository.findByIdWithParticipants(conversation.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Erreur lors de la récupération de la conversation créée"));
            
            return toConversationResponse(conversation, currentUser);
        } catch (IllegalArgumentException e) {
            log.error("Erreur de validation lors de la création de la conversation : {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erreur inattendue lors de la création de la conversation", e);
            throw new IllegalArgumentException("Erreur lors de la création de la conversation : " + e.getMessage());
        }
    }
    
    /**
     * Envoie un message dans une conversation
     */
    @Transactional
    public MessageResponse sendMessage(User sender, UUID conversationId, CreateMessageRequest request) {
        log.info("Envoi d'un message dans la conversation {} par {}", conversationId, sender.getId());
        
        // Vérifier que l'étudiant a activé la messagerie
        if (sender.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
            if (!Boolean.TRUE.equals(sender.getMessagingActivated())) {
                throw new IllegalArgumentException("Vous devez activer la messagerie avec un code d'activation avant de pouvoir envoyer des messages");
            }
        }
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation introuvable"));
        
        // Vérifier que l'utilisateur est bien participant
        if (!conversation.isParticipant(sender)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à envoyer des messages dans cette conversation");
        }
        
        // Créer le message
        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .content(request.content())
                .isRead(false)
                .createdAt(Instant.now())
                .build();
        
        message = messageRepository.save(message);
        
        // Mettre à jour la date de dernière modification de la conversation
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
        
        // Récupérer le destinataire
        User recipient = conversation.getOtherParticipant(sender);
        
        // Créer une notification pour le destinataire
        try {
            notificationService.createNotification(
                    recipient,
                    Notification.NotificationType.MESSAGE_RECEIVED,
                    "Nouveau message",
                    String.format("Vous avez reçu un nouveau message de %s", sender.getEmail()),
                    String.format("{\"conversationId\": \"%s\", \"messageId\": \"%s\"}", conversationId, message.getId())
            );
        } catch (Exception e) {
            log.warn("Erreur lors de la création de la notification : {}", e.getMessage());
        }
        
        return toMessageResponse(message);
    }
    
    /**
     * Récupère toutes les conversations d'un utilisateur
     */
    @Transactional(readOnly = true)
    public List<ConversationSummary> getUserConversations(User user) {
        log.info("Récupération des conversations de l'utilisateur {}", user.getId());
        
        try {
            List<Conversation> conversations = conversationRepository.findByParticipant(user.getId());
            
            if (conversations == null || conversations.isEmpty()) {
                log.info("Aucune conversation trouvée pour l'utilisateur {}", user.getId());
                return List.of();
            }
            
            return conversations.stream()
                    .map(conv -> toConversationSummary(conv, user))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des conversations pour l'utilisateur {}", user.getId(), e);
            return List.of(); // Retourner une liste vide plutôt que de lever une exception
        }
    }
    
    /**
     * Récupère une conversation spécifique avec ses messages
     */
    @Transactional(readOnly = true)
    public ConversationResponse getConversation(User user, UUID conversationId) {
        log.info("Récupération de la conversation {} pour l'utilisateur {}", conversationId, user.getId());
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation introuvable"));
        
        // Vérifier que l'utilisateur est bien participant
        if (!conversation.isParticipant(user)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à accéder à cette conversation");
        }
        
        return toConversationResponse(conversation, user);
    }
    
    /**
     * Récupère tous les messages d'une conversation
     */
    @Transactional(readOnly = true)
    public List<MessageResponse> getConversationMessages(User user, UUID conversationId) {
        log.info("Récupération des messages de la conversation {} pour l'utilisateur {}", conversationId, user.getId());
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation introuvable"));
        
        // Vérifier que l'utilisateur est bien participant
        if (!conversation.isParticipant(user)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à accéder à cette conversation");
        }
        
        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        
        return messages.stream()
                .map(this::toMessageResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Marque tous les messages d'une conversation comme lus
     */
    @Transactional
    public void markConversationAsRead(User user, UUID conversationId) {
        log.info("Marquage de la conversation {} comme lue par l'utilisateur {}", conversationId, user.getId());
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation introuvable"));
        
        // Vérifier que l'utilisateur est bien participant
        if (!conversation.isParticipant(user)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à accéder à cette conversation");
        }
        
        messageRepository.markMessagesAsRead(conversationId, user.getId(), Instant.now());
        
        // Mettre à jour la date de modification de la conversation
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
    }
    
    /**
     * Archive une conversation
     */
    @Transactional
    public void archiveConversation(User user, UUID conversationId) {
        log.info("Archivage de la conversation {} par l'utilisateur {}", conversationId, user.getId());
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation introuvable"));
        
        // Vérifier que l'utilisateur est bien participant
        if (!conversation.isParticipant(user)) {
            throw new IllegalArgumentException("Vous n'êtes pas autorisé à archiver cette conversation");
        }
        
        conversation.setArchived(true);
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
    }
    
    /**
     * Récupère le nombre de conversations non lues
     */
    @Transactional(readOnly = true)
    public Long getUnreadConversationsCount(User user) {
        try {
            Long count = conversationRepository.countUnreadConversations(user.getId());
            return count != null ? count : 0L;
        } catch (Exception e) {
            log.error("Erreur lors du comptage des conversations non lues pour l'utilisateur {}", user.getId(), e);
            return 0L;
        }
    }
    
    /**
     * Convertit une Conversation en ConversationResponse
     */
    private ConversationResponse toConversationResponse(Conversation conversation, User currentUser) {
        try {
            User participant1 = conversation.getParticipant1();
            User participant2 = conversation.getParticipant2();
            User otherParticipant = conversation.getOtherParticipant(currentUser);
            Message lastMessage = conversation.getLastMessage();
            Long unreadCount = conversation.getUnreadCount(currentUser);
            
            // Vérifier que les participants sont chargés
            if (participant1 == null || participant2 == null) {
                log.error("Les participants de la conversation {} ne sont pas chargés", conversation.getId());
                throw new IllegalArgumentException("Erreur lors du chargement des participants de la conversation");
            }
            
            String participant1Name = (participant1.getFirstName() != null && participant1.getLastName() != null)
                    ? participant1.getFirstName() + " " + participant1.getLastName()
                    : (participant1.getEmail() != null ? participant1.getEmail() : "Utilisateur inconnu");
            
            String participant2Name = (participant2.getFirstName() != null && participant2.getLastName() != null)
                    ? participant2.getFirstName() + " " + participant2.getLastName()
                    : (participant2.getEmail() != null ? participant2.getEmail() : "Utilisateur inconnu");
            
            return new ConversationResponse(
                    conversation.getId(),
                    participant1.getId(),
                    participant1.getEmail() != null ? participant1.getEmail() : "",
                    participant1Name,
                    participant2.getId(),
                    participant2.getEmail() != null ? participant2.getEmail() : "",
                    participant2Name,
                    conversation.getSubject(),
                    unreadCount != null ? unreadCount : 0L,
                    lastMessage != null ? lastMessage.getCreatedAt() : conversation.getCreatedAt(),
                    lastMessage != null ? truncateMessage(lastMessage.getContent(), 100) : null,
                    conversation.getArchived() != null ? conversation.getArchived() : false,
                    conversation.getCreatedAt(),
                    conversation.getUpdatedAt()
            );
        } catch (Exception e) {
            log.error("Erreur lors de la conversion de la conversation {} en ConversationResponse", conversation.getId(), e);
            throw new IllegalArgumentException("Erreur lors de la préparation de la réponse : " + e.getMessage());
        }
    }
    
    /**
     * Convertit une Conversation en ConversationSummary
     */
    private ConversationSummary toConversationSummary(Conversation conversation, User currentUser) {
        try {
            User otherParticipant = conversation.getOtherParticipant(currentUser);
            Message lastMessage = conversation.getLastMessage();
            Long unreadCount = conversation.getUnreadCount(currentUser);
            
            String participantName = (otherParticipant != null && otherParticipant.getFirstName() != null && otherParticipant.getLastName() != null)
                    ? otherParticipant.getFirstName() + " " + otherParticipant.getLastName()
                    : (otherParticipant != null && otherParticipant.getEmail() != null ? otherParticipant.getEmail() : "Utilisateur inconnu");
            
            return new ConversationSummary(
                    conversation.getId(),
                    otherParticipant != null ? otherParticipant.getId() : null,
                    otherParticipant != null ? otherParticipant.getEmail() : "",
                    participantName,
                    conversation.getSubject(),
                    unreadCount != null ? unreadCount : 0L,
                    lastMessage != null ? lastMessage.getCreatedAt() : conversation.getCreatedAt(),
                    lastMessage != null ? truncateMessage(lastMessage.getContent(), 50) : null,
                    conversation.getArchived() != null ? conversation.getArchived() : false,
                    conversation.getUpdatedAt()
            );
        } catch (Exception e) {
            log.error("Erreur lors de la conversion de la conversation {} en ConversationSummary", conversation.getId(), e);
            // Retourner un résumé minimal en cas d'erreur
            return new ConversationSummary(
                    conversation.getId(),
                    null,
                    "",
                    "Utilisateur inconnu",
                    conversation.getSubject(),
                    0L,
                    conversation.getCreatedAt(),
                    null,
                    false,
                    conversation.getUpdatedAt()
            );
        }
    }
    
    /**
     * Convertit un Message en MessageResponse
     */
    private MessageResponse toMessageResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getConversation().getId(),
                message.getSender().getId(),
                message.getSender().getEmail(),
                message.getSender().getFirstName() + " " + message.getSender().getLastName(),
                message.getContent(),
                message.getIsRead(),
                message.getReadAt(),
                message.getCreatedAt()
        );
    }
    
    /**
     * Tronque un message pour l'aperçu
     */
    private String truncateMessage(String message, int maxLength) {
        if (message == null) return null;
        if (message.length() <= maxLength) return message;
        return message.substring(0, maxLength) + "...";
    }
}

