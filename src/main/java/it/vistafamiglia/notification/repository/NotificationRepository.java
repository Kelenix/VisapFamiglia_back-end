package it.vistafamiglia.notification.repository;

import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository pour la gestion des notifications en base de données
 *
 * Cette interface étend JpaRepository pour fournir les opérations CRUD
 * de base sur l'entité Notification. Elle inclut également des méthodes
 * personnalisées pour des requêtes spécifiques au domaine métier.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    /**
     * Récupère toutes les notifications d'un utilisateur
     *
     * @param user L'utilisateur destinataire
     * @return Liste des notifications triées par date de création (plus récentes en premier)
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user ORDER BY n.createdAt DESC")
    List<Notification> findByUserOrderByCreatedAtDesc(@Param("user") User user);

    /**
     * Récupère les notifications non lues d'un utilisateur
     *
     * @param user L'utilisateur destinataire
     * @return Liste des notifications non lues
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findUnreadByUser(@Param("user") User user);

    /**
     * Compte le nombre de notifications non lues pour un utilisateur
     *
     * @param user L'utilisateur destinataire
     * @return Nombre de notifications non lues
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user = :user AND n.isRead = false")
    long countUnreadByUser(@Param("user") User user);

    /**
     * Récupère les notifications d'un utilisateur par type
     *
     * @param user L'utilisateur destinataire
     * @param type Le type de notification
     * @return Liste des notifications du type spécifié
     */
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.type = :type ORDER BY n.createdAt DESC")
    List<Notification> findByUserAndType(@Param("user") User user, @Param("type") Notification.NotificationType type);

    /**
     * Marque toutes les notifications d'un utilisateur comme lues
     *
     * @param userId L'ID de l'utilisateur
     * @return Nombre de notifications mises à jour
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.user.id = :userId AND n.isRead = false")
    int markAllAsReadByUserId(@Param("userId") java.util.UUID userId);

    /**
     * Supprime les notifications anciennes d'un utilisateur (plus de 30 jours)
     *
     * @param userId L'ID de l'utilisateur
     * @return Nombre de notifications supprimées
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.user.id = :userId AND n.createdAt < :cutoffDate")
    int deleteOldNotificationsByUserId(@Param("userId") java.util.UUID userId, @Param("cutoffDate") java.time.LocalDateTime cutoffDate);
}
