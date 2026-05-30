package it.vistafamiglia.notification.service;

import it.vistafamiglia.document.repository.DocumentAssignmentRepository;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.entity.PremiumAssignment;
import it.vistafamiglia.notification.repository.NotificationRepository;
import it.vistafamiglia.notification.repository.PremiumAssignmentRepository;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Optional;

/**
 * Service pour la gestion des notifications et assignations premium
 *
 * Ce service gère :
 * - La création et l'envoi de notifications
 * - L'assignation d'étudiants premium à des agents
 * - La récupération des notifications pour les utilisateurs
 * - La gestion des statuts de lecture
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final PremiumAssignmentRepository premiumAssignmentRepository;
    private final UserRepository userRepository;
    private final VisaDossierRepository visaDossierRepository;
    private final DocumentAssignmentRepository documentAssignmentRepository;
    private final SseNotificationService sseNotificationService;

    /**
     * Crée et envoie une notification à un utilisateur
     * 
     * <p>Cette méthode utilise REQUIRES_NEW pour isoler la création de notification
     * dans une transaction séparée. Cela garantit que les erreurs de notification
     * n'affectent pas la transaction principale.</p>
     *
     * @param user L'utilisateur destinataire
     * @param type Le type de notification
     * @param title Le titre de la notification
     * @param message Le message de la notification
     * @param metadata Données supplémentaires (optionnel)
     * @return La notification créée
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Notification createNotification(User user, Notification.NotificationType type, 
                                        String title, String message, String metadata) {
        if (user == null || user.getId() == null) {
            throw new RuntimeException("Utilisateur ou ID utilisateur est null");
        }
        
        log.info("=== DEBUG: Création d'une notification pour l'utilisateur {} (ID: {}) ===", 
            user.getEmail() != null ? user.getEmail() : "null", user.getId());
        
        // Recharger l'utilisateur dans la nouvelle transaction pour éviter les problèmes d'entités détachées
        User managedUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + user.getId()));
        
        if (managedUser == null) {
            throw new RuntimeException("Utilisateur rechargé est null pour l'ID: " + user.getId());
        }
        
        log.info("=== DEBUG: Utilisateur rechargé: {} (ID: {}) ===", 
            managedUser.getEmail() != null ? managedUser.getEmail() : "null", managedUser.getId());
        
        // Créer la notification en utilisant le constructeur pour éviter les problèmes avec le builder Lombok
        Notification notification = new Notification();
        notification.setUser(managedUser);  // S'assurer que l'utilisateur est bien défini
        notification.setType(type != null ? type : Notification.NotificationType.SYSTEM_ANNOUNCEMENT);
        notification.setTitle(title != null ? title : "Notification");
        notification.setMessage(message != null ? message : "");
        notification.setMetadata(metadata);
        notification.setIsRead(false);
        notification.setCreatedAt(Instant.now());
        notification.setChannel("IN_APP");
        notification.setStatus("UNREAD");
        notification.setPriority("MEDIUM");
        notification.setCategory("SYSTEM");
        
        // Vérifier que l'utilisateur est bien défini avant la sauvegarde
        if (notification.getUser() == null) {
            throw new RuntimeException("L'utilisateur de la notification est null avant la sauvegarde");
        }
        
        log.info("=== DEBUG: Notification créée (avant sauvegarde) - User ID: {} ===", 
            notification.getUser() != null ? notification.getUser().getId() : "null");

        Notification savedNotification = notificationRepository.save(notification);
        log.info("=== DEBUG: Notification créée avec l'ID {} pour l'utilisateur {} ===",
            savedNotification.getId(), managedUser.getEmail());

        // Pousser la notification en temps réel via SSE (si l'utilisateur est connecté)
        try {
            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("id",        savedNotification.getId());
            payload.put("title",     savedNotification.getTitle());
            payload.put("message",   savedNotification.getMessage());
            payload.put("type",      savedNotification.getType() != null ? savedNotification.getType().name() : "SYSTEM_ANNOUNCEMENT");
            payload.put("isRead",    false);
            payload.put("createdAt", savedNotification.getCreatedAt());
            sseNotificationService.push(managedUser.getId(), payload);
        } catch (Exception e) {
            log.debug("SSE push ignoré (utilisateur non connecté ou erreur mineure): {}", e.getMessage());
        }

        return savedNotification;
    }

    /**
     * Assigne un étudiant premium à un agent
     *
     * @param studentId L'ID de l'étudiant
     * @param agentId L'ID de l'agent
     * @param assignmentReason La raison de l'assignation
     * @param adminNotes Notes de l'admin
     * @return L'assignation créée
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public PremiumAssignment assignPremiumStudent(UUID studentId, UUID agentId,
                                                String assignmentReason, String adminNotes) {
        log.info("=== DEBUG: Assignation de l'étudiant {} à l'agent {} ===", studentId, agentId);
        
        // Vérifier que l'étudiant existe et charger ses rôles
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
        
        // Forcer l'initialisation des rôles pour éviter les problèmes de lazy loading
        if (student.getRoles() != null) {
            student.getRoles().size(); // Force l'initialisation
        }
        
        log.info("=== DEBUG: Étudiant chargé: {} (ID: {}), Rôles: {} ===", student.getEmail(), student.getId(), student.getRoles());
        
        if (!student.getRoles().contains(it.vistafamiglia.user.entity.RoleName.ROLE_ETUDIANT)) {
            throw new RuntimeException("L'utilisateur n'est pas un étudiant");
        }

        // Note: On permet maintenant l'assignation de tous les étudiants, pas seulement premium
        // L'étudiant peut être premium ou non
        
        // Vérifier que l'agent existe et charger ses rôles
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent non trouvé"));
        
        // Forcer l'initialisation des rôles pour éviter les problèmes de lazy loading
        if (agent.getRoles() != null) {
            agent.getRoles().size(); // Force l'initialisation
        }
        
        log.info("=== DEBUG: Agent chargé: {} (ID: {}), Rôles: {} ===", agent.getEmail(), agent.getId(), agent.getRoles());
        
        if (!agent.getRoles().contains(it.vistafamiglia.user.entity.RoleName.ROLE_AGENT)) {
            throw new RuntimeException("L'utilisateur n'est pas un agent");
        }

        // Vérifier qu'il n'y a pas déjà une assignation active
        if (premiumAssignmentRepository.existsActiveByStudent(student)) {
            throw new RuntimeException("L'étudiant a déjà une assignation active");
        }

        // Créer l'assignation
        PremiumAssignment assignment = PremiumAssignment.builder()
                .student(student)
                .agent(agent)
                .status(PremiumAssignment.AssignmentStatus.ACTIVE)
                .assignmentReason(assignmentReason != null ? assignmentReason : "")
                .adminNotes(adminNotes != null ? adminNotes : "")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        log.info("=== DEBUG: Tentative de sauvegarde de l'assignation ===");
        PremiumAssignment savedAssignment = premiumAssignmentRepository.save(assignment);
        log.info("=== DEBUG: Assignation créée avec l'ID {} ===", savedAssignment.getId());

        // Assigner automatiquement tous les dossiers de l'étudiant à l'agent dans une transaction séparée
        // pour éviter que les erreurs marquent la transaction principale comme rollback-only
        try {
            assignStudentDossiersToAgentInNewTransaction(student.getId(), agent.getId());
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de l'assignation automatique des dossiers: {} ===", e.getMessage(), e);
            // Ne pas bloquer l'assignation si l'assignation des dossiers échoue
        }

        return savedAssignment;
    }

    /**
     * Assigne automatiquement tous les dossiers d'un étudiant à un agent dans une transaction séparée
     * Cette méthode est appelée lors de l'assignation premium d'un étudiant à un agent
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = {RuntimeException.class})
    private void assignStudentDossiersToAgentInNewTransaction(UUID studentId, UUID agentId) {
        try {
            log.info("=== DEBUG: Assignation automatique des dossiers de l'étudiant {} à l'agent {} (transaction séparée) ===", studentId, agentId);
            
            // Recharger les entités dans la nouvelle transaction
            User student = userRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'ID: " + studentId));
            User agent = userRepository.findById(agentId)
                    .orElseThrow(() -> new RuntimeException("Agent non trouvé avec l'ID: " + agentId));
            
            assignStudentDossiersToAgent(student, agent);
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur dans assignStudentDossiersToAgentInNewTransaction: {} ===", e.getMessage(), e);
            // Ne pas propager l'exception - elle sera attrapée par le try-catch dans assignPremiumStudent
            // et ne marquera pas la transaction principale comme rollback-only grâce à REQUIRES_NEW
        }
    }

    /**
     * Assigne automatiquement tous les dossiers d'un étudiant à un agent
     * Cette méthode est appelée dans une transaction séparée
     */
    private void assignStudentDossiersToAgent(User student, User agent) {
        log.info("=== DEBUG: Assignation automatique des dossiers de l'étudiant {} à l'agent {} ===", student.getEmail(), agent.getEmail());
        
        // Récupérer tous les dossiers de l'étudiant
        List<VisaDossier> studentDossiers = visaDossierRepository.findByOwner(student);
        
        if (studentDossiers.isEmpty()) {
            log.info("=== DEBUG: Aucun dossier trouvé pour l'étudiant {} ===", student.getEmail());
            return;
        }
        
        int assignedCount = 0;
        for (VisaDossier dossier : studentDossiers) {
            // Assigner uniquement les dossiers qui ne sont pas déjà assignés et qui sont en statut SUBMITTED
            if (dossier.getAssignedAgent() == null && dossier.getDossierStatus() == DossierStatus.SUBMITTED) {
                dossier.setAssignedAgent(agent);
                dossier.setDossierStatus(DossierStatus.IN_REVIEW);
                dossier.setUpdatedAt(Instant.now());
                visaDossierRepository.save(dossier);
                assignedCount++;
                
                log.info("=== DEBUG: Dossier {} assigné à l'agent {} ===", dossier.getDossierNumber(), agent.getEmail());
                
                // Transmettre tous les documents du dossier à l'agent
                try {
                    transmitDossierDocumentsToAgent(dossier, agent);
                } catch (Exception e) {
                    log.error("=== DEBUG: Erreur lors de la transmission des documents du dossier {}: {} ===", dossier.getId(), e.getMessage(), e);
                    // Ne pas bloquer l'assignation si la transmission des documents échoue
                }
            } else if (dossier.getAssignedAgent() != null && !dossier.getAssignedAgent().getId().equals(agent.getId())) {
                log.warn("=== DEBUG: Le dossier {} est déjà assigné à un autre agent ===", dossier.getDossierNumber());
            }
        }
        
        log.info("=== DEBUG: {} dossiers assignés à l'agent {} pour l'étudiant {} ===", assignedCount, agent.getEmail(), student.getEmail());
    }

    /**
     * Transmet tous les documents d'un dossier à l'agent assigné
     * Les documents sont automatiquement accessibles à l'agent via la relation DocumentAssignment
     * Cette méthode log les documents transmis pour traçabilité
     */
    private void transmitDossierDocumentsToAgent(VisaDossier dossier, User agent) {
        log.info("=== DEBUG: Transmission des documents du dossier {} à l'agent {} ===", dossier.getDossierNumber(), agent.getEmail());
        
        // Récupérer tous les documents assignés au dossier
        List<it.vistafamiglia.document.entity.DocumentAssignment> documentAssignments = 
            documentAssignmentRepository.findByDossier(dossier);
        
        if (documentAssignments.isEmpty()) {
            log.info("=== DEBUG: Aucun document trouvé pour le dossier {} ===", dossier.getDossierNumber());
            return;
        }
        
        int documentCount = 0;
        for (it.vistafamiglia.document.entity.DocumentAssignment assignment : documentAssignments) {
            // Les documents sont déjà liés au dossier via DocumentAssignment
            // Ils sont automatiquement accessibles à l'agent une fois le dossier assigné
            // On log simplement pour traçabilité
            if (assignment.getDocument() != null) {
                documentCount++;
                log.info("=== DEBUG: Document {} ({}) transmis à l'agent {} pour le dossier {} ===", 
                    assignment.getDocument().getId(),
                    assignment.getDocument().getType() != null ? assignment.getDocument().getType().name() : "UNKNOWN",
                    agent.getEmail(),
                    dossier.getDossierNumber());
            }
        }
        
        log.info("=== DEBUG: {} documents transmis à l'agent {} pour le dossier {} ===", 
            documentCount, agent.getEmail(), dossier.getDossierNumber());
    }

    /**
     * Crée les notifications pour l'assignation dans une transaction séparée
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = {RuntimeException.class})
    private void createAssignmentNotificationsInNewTransaction(UUID studentId, UUID agentId, UUID assignmentId) {
        try {
            log.info("=== DEBUG: Création des notifications d'assignation (transaction séparée) ===");
            
            // Recharger les entités dans la nouvelle transaction
            User student = userRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'ID: " + studentId));
            User agent = userRepository.findById(agentId)
                    .orElseThrow(() -> new RuntimeException("Agent non trouvé avec l'ID: " + agentId));
            PremiumAssignment assignment = premiumAssignmentRepository.findById(assignmentId)
                    .orElseThrow(() -> new RuntimeException("Assignation non trouvée avec l'ID: " + assignmentId));
            
            createAssignmentNotifications(student, agent, assignment);
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur dans createAssignmentNotificationsInNewTransaction: {} ===", e.getMessage(), e);
            // Ne pas propager l'exception - elle sera attrapée par le try-catch dans assignPremiumStudent
            // et ne marquera pas la transaction principale comme rollback-only grâce à REQUIRES_NEW
        }
    }

    /**
     * Crée les notifications pour l'assignation
     */
    private void createAssignmentNotifications(User student, User agent, PremiumAssignment assignment) {
        // Notification pour l'étudiant
        try {
            String studentTitle = "Agent Premium Assigné";
            String studentMessage = String.format(
                "Un agent premium (%s %s) vous a été assigné pour un suivi personnalisé. " +
                "Vous pouvez le contacter directement pour toute question concernant votre dossier de visa.",
                agent.getFirstName(), agent.getLastName()
            );
            
            createNotification(student, Notification.NotificationType.PREMIUM_ASSIGNMENT, 
                              studentTitle, studentMessage, null);
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la création de la notification pour l'étudiant {}: {} ===", student.getEmail(), e.getMessage(), e);
            // Continuer même si la notification pour l'étudiant échoue
        }

        // Notification pour l'agent
        try {
            String agentTitle = "Nouvel Étudiant Premium Assigné";
            String agentMessage = String.format(
                "Un étudiant premium (%s %s) vous a été assigné. " +
                "Vous pouvez maintenant le contacter et lui fournir un suivi personnalisé.",
                student.getFirstName(), student.getLastName()
            );
            
            createNotification(agent, Notification.NotificationType.PREMIUM_ASSIGNMENT, 
                              agentTitle, agentMessage, null);
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la création de la notification pour l'agent {}: {} ===", agent.getEmail(), e.getMessage(), e);
            // Continuer même si la notification pour l'agent échoue
        }

        log.info("=== DEBUG: Notifications créées pour l'assignation {} ===", assignment.getId());
    }

    /**
     * Récupère les notifications d'un utilisateur
     *
     * @param userId L'ID de l'utilisateur
     * @return Liste des notifications
     */
    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(UUID userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElse(null);
            
            if (user == null) {
                log.warn("=== DEBUG: Utilisateur {} non trouvé lors de la récupération des notifications ===", userId);
                return List.of();
            }
            
            List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user);
            return notifications != null ? notifications : List.of();
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la récupération des notifications pour l'utilisateur {}: {} ===", userId, e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Récupère les notifications non lues d'un utilisateur
     *
     * @param userId L'ID de l'utilisateur
     * @return Liste des notifications non lues
     */
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(UUID userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElse(null);
            
            if (user == null) {
                log.warn("=== DEBUG: Utilisateur {} non trouvé lors de la récupération des notifications non lues ===", userId);
                return List.of();
            }
            
            List<Notification> notifications = notificationRepository.findUnreadByUser(user);
            return notifications != null ? notifications : List.of();
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors de la récupération des notifications non lues pour l'utilisateur {}: {} ===", userId, e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Marque une notification comme lue
     *
     * @param notificationId L'ID de la notification
     * @param userId L'ID de l'utilisateur (pour vérification de sécurité)
     * @return true si la notification a été marquée comme lue
     */
    @Transactional
    public boolean markAsRead(UUID notificationId, UUID userId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        
        if (notificationOpt.isEmpty()) {
            return false;
        }
        
        Notification notification = notificationOpt.get();
        
        // Vérifier que la notification appartient à l'utilisateur
        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("Accès non autorisé à cette notification");
        }
        
        if (!notification.getIsRead()) {
            notification.setIsRead(true);
            notification.setReadAt(Instant.now());
            notificationRepository.save(notification);
            log.info("=== DEBUG: Notification {} marquée comme lue ===", notificationId);
            return true;
        }
        
        return false;
    }

    /**
     * Marque toutes les notifications d'un utilisateur comme lues
     *
     * @param userId L'ID de l'utilisateur
     * @return Nombre de notifications marquées comme lues
     */
    @Transactional
    public int markAllAsRead(UUID userId) {
        int updatedCount = notificationRepository.markAllAsReadByUserId(userId);
        log.info("=== DEBUG: {} notifications marquées comme lues pour l'utilisateur {} ===", updatedCount, userId);
        return updatedCount;
    }

    /**
     * Récupère le nombre de notifications non lues d'un utilisateur
     *
     * @param userId L'ID de l'utilisateur
     * @return Nombre de notifications non lues
     */
    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElse(null);
            
            if (user == null) {
                log.warn("=== DEBUG: Utilisateur {} non trouvé lors du comptage des notifications non lues ===", userId);
                return 0L;
            }
            
            return notificationRepository.countUnreadByUser(user);
        } catch (Exception e) {
            log.error("=== DEBUG: Erreur lors du comptage des notifications non lues pour l'utilisateur {}: {} ===", userId, e.getMessage(), e);
            return 0L;
        }
    }

    /**
     * Récupère les assignations actives d'un agent
     *
     * @param agentId L'ID de l'agent
     * @return Liste des assignations actives
     */
    @Transactional(readOnly = true)
    public List<PremiumAssignment> getAgentAssignments(UUID agentId) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent non trouvé"));

        List<PremiumAssignment> assignments = premiumAssignmentRepository.findActiveByAgent(agent);

        // Initialiser les champs LAZY pour éviter LazyInitializationException lors de la sérialisation Jackson
        for (PremiumAssignment a : assignments) {
            org.hibernate.Hibernate.initialize(a.getStudent());
            org.hibernate.Hibernate.initialize(a.getAgent());
        }

        return assignments;
    }

    /**
     * Récupère toutes les assignations actives (pour les admins)
     *
     * @return Liste de toutes les assignations actives
     */
    @Transactional(readOnly = true)
    public List<PremiumAssignment> getAllActiveAssignments() {
        // Utiliser une requête simple sans fetch join pour éviter les produits cartésiens
        List<PremiumAssignment> assignments = premiumAssignmentRepository.findAllActive();
        
        log.info("=== DEBUG: findAllActive() a retourné {} assignations ===", assignments.size());
        
        // Utiliser un Set pour garantir l'unicité absolue basée sur l'ID
        java.util.Set<UUID> seenIds = new java.util.HashSet<>();
        java.util.Map<UUID, PremiumAssignment> uniqueMap = new java.util.LinkedHashMap<>();

        for (PremiumAssignment assignment : assignments) {
            UUID id = assignment.getId();
            
            // Vérifier si on a déjà vu cet ID
            if (seenIds.contains(id)) {
                log.warn("=== DEBUG: Doublon détecté dans findAllActive() - ID: {} ===", id);
                continue;
            }
            
            seenIds.add(id);
            
            // Charger l'assignation avec ses relations
            premiumAssignmentRepository.findByIdWithRelations(id).ifPresent(assignmentWithRelations -> {
                // Double vérification pour éviter les doublons
                if (!uniqueMap.containsKey(assignmentWithRelations.getId())) {
                    uniqueMap.put(assignmentWithRelations.getId(), assignmentWithRelations);
                } else {
                    log.warn("=== DEBUG: Doublon détecté lors du chargement des relations - ID: {} ===", assignmentWithRelations.getId());
                }
            });
        }
        
        log.info("=== DEBUG: {} assignations uniques après déduplication ===", uniqueMap.size());
        
        // Retourner la liste triée par date de création décroissante
        return uniqueMap.values().stream()
            .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()))
            .collect(Collectors.toList());
    }

    /**
     * Récupère l'assignation active d'un étudiant
     *
     * @param studentId L'ID de l'étudiant
     * @return L'assignation active (s'il en existe une)
     */
    @Transactional(readOnly = true)
    public Optional<PremiumAssignment> getStudentAssignment(UUID studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));

        Optional<PremiumAssignment> assignment = premiumAssignmentRepository.findActiveByStudent(student);

        // Initialiser les champs LAZY pour éviter LazyInitializationException lors de la sérialisation Jackson
        assignment.ifPresent(a -> {
            org.hibernate.Hibernate.initialize(a.getStudent());
            org.hibernate.Hibernate.initialize(a.getAgent());
        });

        return assignment;
    }

    /**
     * Termine une assignation
     *
     * @param assignmentId L'ID de l'assignation
     * @param reason La raison de la fin d'assignation
     * @return L'assignation mise à jour
     */
    @Transactional
    public PremiumAssignment endAssignment(UUID assignmentId, String reason) {
        PremiumAssignment assignment = premiumAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignation non trouvée"));
        
        assignment.setStatus(PremiumAssignment.AssignmentStatus.COMPLETED);
        assignment.setEndedAt(Instant.now());
        assignment.setUpdatedAt(Instant.now());
        String currentNotes = assignment.getAdminNotes() != null ? assignment.getAdminNotes() : "";
        assignment.setAdminNotes(currentNotes + "\n\nFin d'assignation: " + reason);
        
        premiumAssignmentRepository.save(assignment);
        log.info("=== DEBUG: Assignation {} terminée ===", assignmentId);
        
        // Recharger l'entité avec les relations chargées via fetch join
        return premiumAssignmentRepository.findByIdWithRelations(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignation non trouvée après mise à jour"));
    }
}
