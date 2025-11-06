package it.vistafamiglia.messaging.repository;

import it.vistafamiglia.messaging.entity.Conversation;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    
    /**
     * Trouve toutes les conversations d'un utilisateur
     */
    @Query("SELECT DISTINCT c FROM Conversation c LEFT JOIN FETCH c.participant1 LEFT JOIN FETCH c.participant2 WHERE c.participant1.id = :userId OR c.participant2.id = :userId ORDER BY c.updatedAt DESC")
    List<Conversation> findByParticipant(@Param("userId") Long userId);
    
    /**
     * Trouve une conversation entre deux utilisateurs spécifiques
     */
    @Query("SELECT c FROM Conversation c LEFT JOIN FETCH c.participant1 LEFT JOIN FETCH c.participant2 WHERE " +
           "(c.participant1.id = :userId1 AND c.participant2.id = :userId2) OR " +
           "(c.participant1.id = :userId2 AND c.participant2.id = :userId1)")
    Optional<Conversation> findConversationBetweenUsers(
            @Param("userId1") Long userId1, 
            @Param("userId2") Long userId2
    );
    
    /**
     * Trouve une conversation par ID avec les participants chargés
     */
    @Query("SELECT c FROM Conversation c LEFT JOIN FETCH c.participant1 LEFT JOIN FETCH c.participant2 WHERE c.id = :id")
    Optional<Conversation> findByIdWithParticipants(@Param("id") Long id);
    
    /**
     * Trouve les conversations non archivées d'un utilisateur
     */
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.participant1.id = :userId OR c.participant2.id = :userId) AND " +
           "c.archived = false ORDER BY c.updatedAt DESC")
    List<Conversation> findActiveConversationsByParticipant(@Param("userId") Long userId);
    
    /**
     * Compte les conversations non lues d'un utilisateur
     */
    @Query("SELECT COUNT(DISTINCT c.id) FROM Conversation c JOIN c.messages m WHERE " +
           "(c.participant1.id = :userId OR c.participant2.id = :userId) AND " +
           "m.sender.id != :userId AND m.isRead = false AND c.archived = false")
    Long countUnreadConversations(@Param("userId") Long userId);
}

