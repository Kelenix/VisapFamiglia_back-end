package it.vistafamiglia.notification.controller;

import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.entity.PremiumAssignment;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.notification.service.SseNotificationService;
import it.vistafamiglia.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des notifications
 *
 * Ce contrôleur expose les endpoints pour :
 * - Récupérer les notifications d'un utilisateur
 * - Marquer les notifications comme lues
 * - Gérer les assignations premium
 * - Obtenir les statistiques de notifications
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "Gestion des notifications et assignations premium")
public class NotificationController {

    private final NotificationService notificationService;
    private final SseNotificationService sseNotificationService;

    /**
     * Récupère toutes les notifications de l'utilisateur connecté
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Récupérer les notifications", description = "Récupère toutes les notifications de l'utilisateur connecté")
    public ResponseEntity<List<Notification>> getUserNotifications(@AuthenticationPrincipal User user) {
        try {
            log.info("=== DEBUG: Récupération des notifications pour l'utilisateur {} ===", user.getEmail());
            List<Notification> notifications = notificationService.getUserNotifications(user.getId());
            log.info("=== DEBUG: {} notifications trouvées ===", notifications.size());
            return ResponseEntity.ok(notifications != null ? notifications : List.of());
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la récupération des notifications: {} ===", e.getMessage(), e);
            // Retourner une liste vide au lieu d'une erreur pour éviter les problèmes côté frontend
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Récupère les notifications non lues de l'utilisateur connecté
     */
    @GetMapping("/unread")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Récupérer les notifications non lues", description = "Récupère les notifications non lues de l'utilisateur connecté")
    public ResponseEntity<List<Notification>> getUnreadNotifications(@AuthenticationPrincipal User user) {
        try {
            log.info("=== DEBUG: Récupération des notifications non lues pour l'utilisateur {} ===", user.getEmail());
            List<Notification> notifications = notificationService.getUnreadNotifications(user.getId());
            log.info("=== DEBUG: {} notifications non lues trouvées ===", notifications.size());
            return ResponseEntity.ok(notifications != null ? notifications : List.of());
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la récupération des notifications non lues: {} ===", e.getMessage(), e);
            // Retourner une liste vide au lieu d'une erreur pour éviter les problèmes côté frontend
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Récupère le nombre de notifications non lues
     */
    @GetMapping("/unread-count")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Compter les notifications non lues", description = "Récupère le nombre de notifications non lues de l'utilisateur connecté")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@AuthenticationPrincipal User user) {
        try {
            log.info("=== DEBUG: Comptage des notifications non lues pour l'utilisateur {} ===", user.getEmail());
            long count = notificationService.getUnreadCount(user.getId());
            log.info("=== DEBUG: {} notifications non lues ===", count);
            return ResponseEntity.ok(Map.of("unreadCount", count));
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors du comptage des notifications: {} ===", e.getMessage(), e);
            // Retourner 0 au lieu d'une erreur pour éviter les problèmes côté frontend
            return ResponseEntity.ok(Map.of("unreadCount", 0L));
        }
    }

    /**
     * Marque une notification comme lue
     */
    @PatchMapping("/{notificationId}/read")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Marquer comme lue", description = "Marque une notification comme lue")
    public ResponseEntity<Map<String, String>> markAsRead(@PathVariable UUID notificationId,
                                                         @AuthenticationPrincipal User user) {
        try {
            log.info("=== DEBUG: Marquage de la notification {} comme lue par l'utilisateur {} ===", notificationId, user.getEmail());
            boolean success = notificationService.markAsRead(notificationId, user.getId());
            
            if (success) {
                log.info("=== DEBUG: Notification {} marquée comme lue avec succès ===", notificationId);
                return ResponseEntity.ok(Map.of("message", "Notification marquée comme lue", "success", "true"));
            } else {
                log.warn("=== DEBUG: Notification {} déjà lue ou non trouvée ===", notificationId);
                return ResponseEntity.ok(Map.of("message", "Notification déjà lue", "success", "false"));
            }
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors du marquage de la notification: {} ===", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Marque toutes les notifications comme lues
     */
    @PatchMapping("/mark-all-read")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Marquer toutes comme lues", description = "Marque toutes les notifications de l'utilisateur comme lues")
    public ResponseEntity<Map<String, Object>> markAllAsRead(@AuthenticationPrincipal User user) {
        try {
            log.info("=== DEBUG: Marquage de toutes les notifications comme lues pour l'utilisateur {} ===", user.getEmail());
            int updatedCount = notificationService.markAllAsRead(user.getId());
            log.info("=== DEBUG: {} notifications marquées comme lues ===", updatedCount);
            
            return ResponseEntity.ok(Map.of(
                "message", "Toutes les notifications ont été marquées comme lues",
                "updatedCount", updatedCount,
                "success", true
            ));
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors du marquage de toutes les notifications: {} ===", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Récupère les assignations actives d'un agent
     */
    @GetMapping("/agent/assignments")
    @PreAuthorize("hasRole('ROLE_AGENT')")
    @Operation(summary = "Récupérer les assignations agent", description = "Récupère les assignations actives d'un agent")
    public ResponseEntity<List<PremiumAssignment>> getAgentAssignments(@AuthenticationPrincipal User agent) {
        try {
            log.info("=== DEBUG: Récupération des assignations pour l'agent {} ===", agent.getEmail());
            List<PremiumAssignment> assignments = notificationService.getAgentAssignments(agent.getId());
            log.info("=== DEBUG: {} assignations trouvées ===", assignments.size());
            return ResponseEntity.ok(assignments);
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la récupération des assignations agent: {} ===", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Récupère l'assignation active d'un étudiant
     */
    @GetMapping("/student/assignment")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Récupérer l'assignation étudiant", description = "Récupère l'assignation active d'un étudiant")
    public ResponseEntity<Map<String, Object>> getStudentAssignment(@AuthenticationPrincipal User student) {
        try {
            log.info("=== DEBUG: Récupération de l'assignation pour l'étudiant {} ===", student.getEmail());
            Optional<PremiumAssignment> assignment = notificationService.getStudentAssignment(student.getId());
            
            if (assignment.isPresent()) {
                log.info("=== DEBUG: Assignation trouvée pour l'étudiant {} ===", student.getEmail());
                return ResponseEntity.ok(Map.of(
                    "hasAssignment", true,
                    "assignment", assignment.get()
                ));
            } else {
                log.info("=== DEBUG: Aucune assignation trouvée pour l'étudiant {} ===", student.getEmail());
                return ResponseEntity.ok(Map.of("hasAssignment", false));
            }
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la récupération de l'assignation étudiant: {} ===", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Endpoint SSE — connexion temps réel pour les notifications.
     * Le client s'abonne via EventSource et reçoit les notifications dès leur création.
     * Utilise le cookie httpOnly pour l'authentification (pas de header custom nécessaire).
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Stream SSE des notifications en temps réel")
    public SseEmitter streamNotifications(@AuthenticationPrincipal User user) {
        return sseNotificationService.subscribe(user.getId());
    }
}
