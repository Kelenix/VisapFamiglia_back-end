package it.vistafamiglia.messaging.repository;

import it.vistafamiglia.messaging.entity.Conversation;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    /**
     * Trouve toutes les conversations d'un utilisateur
     */
    @Query("SELECT DISTINCT c FROM Conversation c LEFT JOIN FETCH c.participant1 LEFT JOIN FETCH c.participant2 WHERE c.participant1.id = :userId OR c.participant2.id = :userId ORDER BY c.updatedAt DESC")
    List<Conversation> findByParticipant(@Param("userId") UUID userId);

    /**
     * Trouve une conversation entre deux utilisateurs spécifiques
     */
    @Query("SELECT c FROM Conversation c LEFT JOIN FETCH c.participant1 LEFT JOIN FETCH c.participant2 WHERE " +
           "(c.participant1.id = :userId1 AND c.participant2.id = :userId2) OR " +
           "(c.participant1.id = :userId2 AND c.participant2.id = :userId1)")
    Optional<Conversation> findConversationBetweenUsers(
            @Param("userId1") UUID userId1,
            @Param("userId2") UUID userId2
    );

    /**
     * Trouve une conversation par ID avec les participants chargés
     */
    @Query("SELECT c FROM Conversation c LEFT JOIN FETCH c.participant1 LEFT JOIN FETCH c.participant2 WHERE c.id = :id")
    Optional<Conversation> findByIdWithParticipants(@Param("id") UUID id);

    /**
     * Trouve les conversations non archivées d'un utilisateur
     */
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.participant1.id = :userId OR c.participant2.id = :userId) AND " +
           "c.archived = false ORDER BY c.updatedAt DESC")
    List<Conversation> findActiveConversationsByParticipant(@Param("userId") UUID userId);

    /**
     * Compte les conversations non lues d'un utilisateur
     */
    @Query("SELECT COUNT(DISTINCT c.id) FROM Conversation c JOIN c.messages m WHERE " +
           "(c.participant1.id = :userId OR c.participant2.id = :userId) AND " +
           "m.sender.id != :userId AND m.isRead = false AND c.archived = false")
    Long countUnreadConversations(@Param("userId") UUID userId);
}

