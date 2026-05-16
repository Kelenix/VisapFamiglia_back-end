package it.vistafamiglia.messaging.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Entité représentant une conversation privée entre utilisateurs
 * 
 * Une conversation peut être entre :
 * - Étudiant ↔ Agent
 * - Étudiant ↔ Admin
 * - Agent ↔ Admin
 * 
 * Supporte les conversations 1-à-1 uniquement pour simplifier la gestion
 */
@Entity
@Table(name = "conversations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Participant 1 de la conversation
     * Généralement l'étudiant ou l'initiateur
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant1_id", nullable = false)
    private User participant1;
    
    /**
     * Participant 2 de la conversation
     * Généralement l'agent ou le destinataire
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant2_id", nullable = false)
    private User participant2;
    
    /**
     * Titre/subject de la conversation
     * Peut être null pour les conversations simples
     */
    @Column(length = 255)
    private String subject;
    
    /**
     * Indique si la conversation est archivée
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean archived = false;
    
    /**
     * Date de création de la conversation
     */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
    
    /**
     * Date de dernière mise à jour
     */
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();
    
    /**
     * Messages de la conversation
     */
    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    @OrderBy("createdAt ASC")
    private List<Message> messages = new ArrayList<>();
    
    /**
     * Vérifie si un utilisateur est participant de cette conversation
     */
    public boolean isParticipant(User user) {
        if (user == null || user.getId() == null || participant1 == null || participant2 == null) {
            return false;
        }
        try {
            return (participant1.getId() != null && participant1.getId().equals(user.getId())) || 
                   (participant2.getId() != null && participant2.getId().equals(user.getId()));
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Retourne l'autre participant de la conversation
     */
    public User getOtherParticipant(User currentUser) {
        if (currentUser == null || participant1 == null || participant2 == null) {
            return null;
        }
        if (participant1.getId() != null && participant1.getId().equals(currentUser.getId())) {
            return participant2;
        }
        if (participant2.getId() != null && participant2.getId().equals(currentUser.getId())) {
            return participant1;
        }
        return null;
    }
    
    /**
     * Retourne le dernier message de la conversation
     */
    public Message getLastMessage() {
        if (messages == null || messages.isEmpty()) {
            return null;
        }
        try {
            return messages.get(messages.size() - 1);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Retourne le nombre de messages non lus pour un utilisateur
     */
    public long getUnreadCount(User user) {
        if (messages == null || messages.isEmpty() || user == null) return 0;
        try {
            return messages.stream()
                    .filter(m -> m != null && m.getSender() != null && 
                            !m.getSender().getId().equals(user.getId()) && 
                            Boolean.FALSE.equals(m.getIsRead()))
                    .count();
        } catch (Exception e) {
            return 0L;
        }
    }
}

