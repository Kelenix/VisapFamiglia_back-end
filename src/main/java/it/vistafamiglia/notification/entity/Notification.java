package it.vistafamiglia.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import it.vistafamiglia.user.entity.User;
import java.time.Instant;
import java.util.UUID;

/**
 * Entité représentant une notification dans le système VisApp Famiglia.
 *
 * Cette classe gère les notifications envoyées aux utilisateurs pour les informer
 * des événements importants comme l'assignation d'un agent premium, les mises à jour
 * de dossier, etc.
 *
 * Caractéristiques principales :
 * - Notifications ciblées par utilisateur
 * - Types de notifications prédéfinis
 * - Statut de lecture (lu/non lu)
 * - Timestamps pour l'audit
 * - Messages personnalisables
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Entity
@Table(name = "notifications", indexes = {
    @jakarta.persistence.Index(name = "idx_notifications_user",    columnList = "recipient_id"),
    @jakarta.persistence.Index(name = "idx_notifications_is_read", columnList = "is_read")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    /**
     * Identifiant unique de la notification
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Utilisateur destinataire de la notification
     */
    @ManyToOne(fetch = FetchType.EAGER)  // Charger immédiatement pour éviter les problèmes de lazy loading
    @JoinColumn(name = "recipient_id", nullable = false, updatable = false, insertable = true)
    private User user;

    /**
     * Type de notification
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    /**
     * Titre de la notification
     */
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    /**
     * Message de la notification
     */
    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    /**
     * Statut de lecture de la notification
     */
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = Boolean.FALSE;

    /**
     * Date de création de la notification
     */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Date de lecture de la notification
     */
    @Column(name = "read_at")
    private Instant readAt;

    /**
     * Données supplémentaires au format JSON (optionnel)
     * Permet de stocker des informations contextuelles
     */
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    /**
     * Canal de notification (IN_APP, EMAIL, SMS, etc.)
     */
    @Builder.Default
    @Column(name = "channel", nullable = false, length = 20)
    private String channel = "IN_APP";

    /**
     * Statut de la notification (UNREAD, READ, etc.)
     */
    @Builder.Default
    @Column(name = "status", length = 20)
    private String status = "UNREAD";

    /**
     * Priorité de la notification (LOW, MEDIUM, HIGH)
     */
    @Builder.Default
    @Column(name = "priority", length = 20)
    private String priority = "MEDIUM";

    /**
     * Catégorie de la notification
     */
    @Builder.Default
    @Column(name = "category", nullable = false, length = 100)
    private String category = "SYSTEM";

    /**
     * Énumération des types de notifications
     */
    public enum NotificationType {
        // Notifications Premium
        PREMIUM_ASSIGNMENT("Assignation Premium", "Vous avez été assigné à un agent premium"),
        AGENT_CONTACT("Contact Agent", "Votre agent premium vous a contacté"),
        
        // Notifications Dossier
        DOSSIER_SUBMITTED("Dossier Soumis", "Votre dossier de visa a été soumis avec succès"),
        DOSSIER_ASSIGNED("Dossier Assigné", "Votre dossier a été assigné à un agent"),
        DOSSIER_IN_REVIEW("Dossier en Révision", "Votre dossier est en cours de révision"),
        DOSSIER_APPROVED("Dossier Approuvé", "Félicitations ! Votre dossier a été approuvé"),
        DOSSIER_REJECTED("Dossier Rejeté", "Votre dossier a été rejeté"),
        DOSSIER_UPDATE("Mise à jour Dossier", "Votre dossier a été mis à jour"),
        
        // Notifications Agent
        AGENT_ASSIGNED_DOSSIER("Nouveau Dossier Assigné", "Un nouveau dossier vous a été assigné"),
        AGENT_DOSSIER_APPROVED("Dossier Approuvé", "Votre dossier a été approuvé par l'admin"),
        AGENT_DOSSIER_REJECTED("Dossier Rejeté", "Votre dossier a été rejeté par l'admin"),
        
        // Notifications Admin
        ADMIN_NEW_DOSSIER("Nouveau Dossier", "Un nouveau dossier a été soumis"),
        ADMIN_DOSSIER_REVIEWED("Dossier Révisé", "Un dossier a été mis en révision"),
        ADMIN_DOSSIER_APPROVED("Dossier Approuvé", "Un dossier a été approuvé"),
        ADMIN_DOSSIER_REJECTED("Dossier Rejeté", "Un dossier a été rejeté"),
        
        // Notifications Validation/Onboarding
        CERTIFICATE_VALIDATED("Certificat Validé", "Votre certificat B2 a été validé"),
        CERTIFICATE_REJECTED("Certificat Rejeté", "Votre certificat B2 a été rejeté"),
        ONBOARDING_STEP_COMPLETED("Étape Complétée", "Vous avez complété une étape de l'onboarding"),
        ONBOARDING_COMPLETED("Onboarding Terminé", "Félicitations ! Votre onboarding est terminé"),
        
        // Notifications Système
        SYSTEM_ANNOUNCEMENT("Annonce Système", "Annonce importante du système"),
        REMINDER("Rappel", "Rappel important"),
        WELCOME("Bienvenue", "Bienvenue sur VisApp Famiglia"),
        
        // Notifications Messagerie
        MESSAGE_RECEIVED("Nouveau Message", "Vous avez reçu un nouveau message");

        private final String displayName;
        private final String defaultMessage;

        NotificationType(String displayName, String defaultMessage) {
            this.displayName = displayName;
            this.defaultMessage = defaultMessage;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDefaultMessage() {
            return defaultMessage;
        }
    }
}
