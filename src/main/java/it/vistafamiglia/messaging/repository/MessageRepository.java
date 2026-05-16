package it.vistafamiglia.messaging.repository;

import it.vistafamiglia.messaging.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    /**
     * Trouve tous les messages d'une conversation
     */
    List<Message> findByConversationIdOrderByCreatedAtAsc(UUID conversationId);

    /**
     * Compte les messages non lus dans une conversation pour un utilisateur
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.conversation.id = :conversationId " +
           "AND m.sender.id != :userId AND m.isRead = false")
    Long countUnreadMessages(@Param("conversationId") UUID conversationId, @Param("userId") UUID userId);

    /**
     * Marque tous les messages d'une conversation comme lus pour un utilisateur
     */
    @Modifying
    @Query("UPDATE Message m SET m.isRead = true, m.readAt = :readAt WHERE " +
           "m.conversation.id = :conversationId AND m.sender.id != :userId AND m.isRead = false")
    int markMessagesAsRead(@Param("conversationId") UUID conversationId,
                          @Param("userId") UUID userId,
                          @Param("readAt") Instant readAt);
}

