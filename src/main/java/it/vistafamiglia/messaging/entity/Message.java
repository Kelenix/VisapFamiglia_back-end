package it.vistafamiglia.messaging.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant un message dans une conversation
 */
@Entity
@Table(name = "messages", indexes = {
    @jakarta.persistence.Index(name = "idx_messages_conversation", columnList = "conversation_id"),
    @jakarta.persistence.Index(name = "idx_messages_created_at",   columnList = "created_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Conversation à laquelle appartient ce message
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;
    
    /**
     * Utilisateur qui a envoyé le message
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;
    
    /**
     * Contenu du message
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;
    
    /**
     * Indique si le message a été lu
     */
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;
    
    /**
     * Date de lecture du message
     */
    @Column(name = "read_at")
    private Instant readAt;
    
    /**
     * Date de création du message
     */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
    
    /**
     * Marquer le message comme lu
     */
    public void markAsRead() {
        this.isRead = true;
        this.readAt = Instant.now();
    }
}

