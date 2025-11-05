package it.vistafamiglia.agent.service;

import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.repository.NotificationRepository;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AgentService {

    private final VisaDossierRepository visaDossierRepository;
    private final NotificationRepository notificationRepository;

    /**
     * Récupère le dashboard de l'agent avec ses statistiques et dossiers assignés
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAgentDashboard(User agent) {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Statistiques des dossiers assignés à l'agent
        long totalDossiers = visaDossierRepository.countByAssignedAgent(agent);
        long pendingDossiers = visaDossierRepository.countByAssignedAgentAndDossierStatus(agent, DossierStatus.SUBMITTED);
        long inReviewDossiers = visaDossierRepository.countByAssignedAgentAndDossierStatus(agent, DossierStatus.IN_REVIEW);
        long approvedDossiers = visaDossierRepository.countByAssignedAgentAndDossierStatus(agent, DossierStatus.APPROVED);
        long rejectedDossiers = visaDossierRepository.countByAssignedAgentAndDossierStatus(agent, DossierStatus.REJECTED);
        
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalDossiers", totalDossiers);
        stats.put("pendingDossiers", pendingDossiers);
        stats.put("inReviewDossiers", inReviewDossiers);
        stats.put("approvedDossiers", approvedDossiers);
        stats.put("rejectedDossiers", rejectedDossiers);
        
        dashboard.put("statistics", stats);
        
        // Dossiers en attente
        List<VisaDossier> pending = visaDossierRepository.findByAssignedAgentAndDossierStatus(agent, DossierStatus.SUBMITTED);
        dashboard.put("pendingDossiers", pending);
        
        // Dossiers en révision
        List<VisaDossier> inReview = visaDossierRepository.findByAssignedAgentAndDossierStatus(agent, DossierStatus.IN_REVIEW);
        dashboard.put("inReviewDossiers", inReview);
        
        return dashboard;
    }

    /**
     * Récupère tous les dossiers assignés à l'agent
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAssignedDossiers(User agent) {
        return visaDossierRepository.findByAssignedAgent(agent);
    }

    /**
     * Récupère les dossiers assignés à l'agent avec un statut spécifique
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getDossiersByStatus(User agent, DossierStatus status) {
        return visaDossierRepository.findByAssignedAgentAndDossierStatus(agent, status);
    }

    /**
     * Récupère les dossiers traités (approuvés ou rejetés) assignés à l'agent
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getProcessedDossiers(User agent) {
        List<VisaDossier> approved = visaDossierRepository.findByAssignedAgentAndDossierStatus(agent, DossierStatus.APPROVED);
        List<VisaDossier> rejected = visaDossierRepository.findByAssignedAgentAndDossierStatus(agent, DossierStatus.REJECTED);
        
        List<VisaDossier> processed = new java.util.ArrayList<>();
        processed.addAll(approved);
        processed.addAll(rejected);
        
        return processed;
    }

    /**
     * Récupère les dossiers disponibles (non assignés) que l'agent peut s'assigner
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAvailableDossiers() {
        return visaDossierRepository.findByAssignedAgentIsNullAndDossierStatus(DossierStatus.SUBMITTED);
    }

    /**
     * Assigne un dossier à l'agent (auto-assignation)
     */
    @Transactional
    public VisaDossier assignDossierToAgent(Long dossierId, User agent) {
        System.out.println("=== DEBUG: Tentative d'assignation du dossier " + dossierId + " par l'agent " + agent.getEmail());
        
        // Utiliser une requête atomique pour éviter les race conditions
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut actuel: " + dossier.getDossierStatus() + " ===");
        
        // Vérifier que le dossier n'est pas déjà assigné
        if (dossier.getAssignedAgent() != null) {
            // Vérifier si c'est le même agent qui essaie de s'assigner le dossier
            if (dossier.getAssignedAgent().getId().equals(agent.getId())) {
                System.out.println("=== DEBUG: L'agent est déjà assigné à ce dossier ===");
                // L'agent est déjà assigné à ce dossier, retourner le dossier
                return dossier;
            } else {
                throw new RuntimeException("Ce dossier est déjà assigné à un autre agent");
            }
        }
        
        // Vérifier que le dossier est en statut SUBMITTED
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED) {
            throw new RuntimeException("Ce dossier ne peut pas être assigné dans son état actuel. Statut actuel: " + dossier.getDossierStatus());
        }
        
        // Assigner l'agent au dossier
        dossier.setAssignedAgent(agent);
        // CORRECTION: Changer le statut pour indiquer que le dossier est pris en charge
        // Le statut passe à IN_REVIEW pour montrer que l'agent examine le dossier
        dossier.setDossierStatus(DossierStatus.IN_REVIEW);
        dossier.setUpdatedAt(Instant.now());
        
        VisaDossier savedDossier = visaDossierRepository.save(dossier);
        System.out.println("=== DEBUG: Dossier assigné avec succès - Agent: " + agent.getEmail() + ", Statut: " + savedDossier.getDossierStatus() + " ===");
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            Notification studentNotification = Notification.builder()
                .user(student)
                .type(Notification.NotificationType.DOSSIER_ASSIGNED)
                .title("Dossier Assigné à un Agent")
                .message("Votre dossier " + savedDossier.getDossierNumber() + " a été assigné à l'agent " + agent.getFirstName() + " " + agent.getLastName() + " et est en cours de traitement.")
                .metadata("{\"dossierId\": " + savedDossier.getId() + ", \"agentId\": " + agent.getId() + "}")
                .isRead(false)
                .createdAt(Instant.now())
                .build();
            notificationRepository.save(studentNotification);
            
            // Créer une notification pour l'agent
            Notification agentNotification = Notification.builder()
                .user(agent)
                .type(Notification.NotificationType.AGENT_ASSIGNED_DOSSIER)
                .title("Nouveau Dossier Assigné")
                .message("Un nouveau dossier " + savedDossier.getDossierNumber() + " de " + student.getFirstName() + " " + student.getLastName() + " vous a été assigné.")
                .metadata("{\"dossierId\": " + savedDossier.getId() + ", \"studentId\": " + student.getId() + "}")
                .isRead(false)
                .createdAt(Instant.now())
                .build();
            notificationRepository.save(agentNotification);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la création des notifications: " + e.getMessage() + " ===");
        }
        
        return savedDossier;
    }

    /**
     * Met un dossier en révision
     */
    @Transactional
    public VisaDossier reviewDossier(Long dossierId, User agent) {
        System.out.println("=== DEBUG: Tentative de mise en révision du dossier " + dossierId + " par l'agent " + agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut actuel: " + dossier.getDossierStatus() + " ===");
        
        // Vérifier que le dossier est assigné à cet agent
        if (dossier.getAssignedAgent() == null || !dossier.getAssignedAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("Ce dossier n'est pas assigné à cet agent");
        }
        
        // Vérifier que le dossier est en statut SUBMITTED
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED) {
            throw new RuntimeException("Ce dossier ne peut pas être mis en révision dans son état actuel. Statut actuel: " + dossier.getDossierStatus());
        }
        
        dossier.setDossierStatus(DossierStatus.IN_REVIEW);
        dossier.setUpdatedAt(Instant.now());
        
        VisaDossier savedDossier = visaDossierRepository.save(dossier);
        System.out.println("=== DEBUG: Dossier mis en révision avec succès - Statut: " + savedDossier.getDossierStatus() + " ===");
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            Notification notification = Notification.builder()
                .user(student)
                .type(Notification.NotificationType.DOSSIER_IN_REVIEW)
                .title("Dossier en Révision")
                .message("Votre dossier " + savedDossier.getDossierNumber() + " est maintenant en cours de révision par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ".")
                .metadata("{\"dossierId\": " + savedDossier.getId() + ", \"agentId\": " + agent.getId() + "}")
                .isRead(false)
                .createdAt(Instant.now())
                .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la création de la notification: " + e.getMessage() + " ===");
        }
        
        return savedDossier;
    }

    /**
     * Approuve un dossier
     */
    @Transactional
    public VisaDossier approveDossier(Long dossierId, User agent) {
        System.out.println("=== DEBUG: Tentative d'approbation du dossier " + dossierId + " par l'agent " + agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut actuel: " + dossier.getDossierStatus() + " ===");
        
        // Vérifier que le dossier est assigné à cet agent
        if (dossier.getAssignedAgent() == null || !dossier.getAssignedAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("Ce dossier n'est pas assigné à cet agent");
        }
        
        // Vérifier que le dossier est en statut SUBMITTED ou IN_REVIEW
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED && dossier.getDossierStatus() != DossierStatus.IN_REVIEW) {
            throw new RuntimeException("Ce dossier ne peut pas être approuvé dans son état actuel. Statut actuel: " + dossier.getDossierStatus());
        }
        
        dossier.setDossierStatus(DossierStatus.APPROVED);
        dossier.setUpdatedAt(Instant.now());
        
        VisaDossier savedDossier = visaDossierRepository.save(dossier);
        System.out.println("=== DEBUG: Dossier approuvé avec succès - Statut: " + savedDossier.getDossierStatus() + " ===");
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            Notification notification = Notification.builder()
                .user(student)
                .type(Notification.NotificationType.DOSSIER_APPROVED)
                .title("Dossier Approuvé")
                .message("Félicitations ! Votre dossier " + savedDossier.getDossierNumber() + " a été approuvé par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ".")
                .metadata("{\"dossierId\": " + savedDossier.getId() + ", \"agentId\": " + agent.getId() + "}")
                .isRead(false)
                .createdAt(Instant.now())
                .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la création de la notification: " + e.getMessage() + " ===");
        }
        
        return savedDossier;
    }

    /**
     * Rejette un dossier avec une raison
     */
    @Transactional
    public VisaDossier rejectDossier(Long dossierId, String reason, User agent) {
        System.out.println("=== DEBUG: Tentative de rejet du dossier " + dossierId + " par l'agent " + agent.getEmail() + " avec raison: " + reason);
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut actuel: " + dossier.getDossierStatus() + " ===");
        
        // Vérifier que le dossier est assigné à cet agent
        if (dossier.getAssignedAgent() == null || !dossier.getAssignedAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("Ce dossier n'est pas assigné à cet agent");
        }
        
        // Vérifier que le dossier est en statut SUBMITTED ou IN_REVIEW
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED && dossier.getDossierStatus() != DossierStatus.IN_REVIEW) {
            throw new RuntimeException("Ce dossier ne peut pas être rejeté dans son état actuel. Statut actuel: " + dossier.getDossierStatus());
        }
        
        dossier.setDossierStatus(DossierStatus.REJECTED);
        dossier.setRejectionReason(reason);
        dossier.setUpdatedAt(Instant.now());
        
        VisaDossier savedDossier = visaDossierRepository.save(dossier);
        System.out.println("=== DEBUG: Dossier rejeté avec succès - Statut: " + savedDossier.getDossierStatus() + ", Raison: " + savedDossier.getRejectionReason() + " ===");
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            Notification notification = Notification.builder()
                .user(student)
                .type(Notification.NotificationType.DOSSIER_REJECTED)
                .title("Dossier Rejeté")
                .message("Votre dossier " + savedDossier.getDossierNumber() + " a été rejeté par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ". Raison: " + reason)
                .metadata("{\"dossierId\": " + savedDossier.getId() + ", \"agentId\": " + agent.getId() + ", \"reason\": \"" + reason + "\"}")
                .isRead(false)
                .createdAt(Instant.now())
                .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la création de la notification: " + e.getMessage() + " ===");
        }
        
        return savedDossier;
    }

    /**
     * Récupère les détails d'un dossier (assigné à l'agent ou disponible pour assignation)
     */
    @Transactional(readOnly = true)
    public VisaDossier getDossierDetails(Long dossierId, User agent) {
        System.out.println("=== DEBUG: Récupération des détails du dossier " + dossierId + " par l'agent " + agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut: " + dossier.getDossierStatus() + ", Agent assigné: " + (dossier.getAssignedAgent() != null ? dossier.getAssignedAgent().getEmail() : "Aucun") + " ===");

        // Vérifier que le dossier est soit assigné à cet agent, soit disponible pour assignation
        if (dossier.getAssignedAgent() != null && !dossier.getAssignedAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("Ce dossier est assigné à un autre agent");
        }

        // Vérifier que le dossier est en statut SUBMITTED ou IN_REVIEW
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED && dossier.getDossierStatus() != DossierStatus.IN_REVIEW) {
            throw new RuntimeException("Ce dossier ne peut pas être consulté dans son état actuel. Statut: " + dossier.getDossierStatus());
        }

        System.out.println("=== DEBUG: Accès autorisé aux détails du dossier " + dossierId + " ===");
        return dossier;
    }
}