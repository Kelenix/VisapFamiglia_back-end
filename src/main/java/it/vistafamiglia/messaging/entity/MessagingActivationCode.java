package it.vistafamiglia.messaging.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant un code d'activation pour la messagerie
 * 
 * Cette entité stocke les codes d'activation générés par l'administrateur
 * pour permettre aux étudiants d'activer leur accès à la messagerie.
 */
@Entity
@Table(name = "messaging_activation_codes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessagingActivationCode {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Code d'activation unique généré automatiquement
     */
    @Column(name = "activation_code", unique = true, nullable = false, length = 20)
    private String activationCode;
    
    /**
     * Étudiant pour lequel ce code a été généré
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;
    
    /**
     * Indique si le code a été utilisé
     */
    @Column(name = "used", nullable = false)
    @Builder.Default
    private Boolean used = Boolean.FALSE;
    
    /**
     * Date de création du code
     */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
    
    /**
     * Date d'utilisation du code (si utilisé)
     */
    @Column(name = "used_at")
    private Instant usedAt;
    
    /**
     * Administrateur qui a généré le code
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;
}

