package it.vistafamiglia.agent.service;

import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.notification.entity.PremiumAssignment;
import it.vistafamiglia.notification.repository.PremiumAssignmentRepository;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AgentService {

    private final VisaDossierRepository visaDossierRepository;
    private final NotificationService notificationService;
    private final PremiumAssignmentRepository premiumAssignmentRepository;

    /**
     * Récupère le dashboard de l'agent avec ses statistiques et dossiers assignés
     * L'agent ne voit que les dossiers des étudiants qui lui sont assignés par l'admin via PremiumAssignment
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAgentDashboard(User agent) {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Récupérer tous les dossiers des étudiants assignés à cet agent
        List<VisaDossier> allDossiers = getAllDossiers(agent);
        
        // Calculer les statistiques
        long totalDossiers = allDossiers.size();
        long pendingDossiers = allDossiers.stream()
                .filter(d -> d.getDossierStatus() == DossierStatus.SUBMITTED)
                .count();
        long inReviewDossiers = allDossiers.stream()
                .filter(d -> d.getDossierStatus() == DossierStatus.IN_REVIEW)
                .count();
        long approvedDossiers = allDossiers.stream()
                .filter(d -> d.getDossierStatus() == DossierStatus.APPROVED)
                .count();
        long rejectedDossiers = allDossiers.stream()
                .filter(d -> d.getDossierStatus() == DossierStatus.REJECTED)
                .count();
        
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalDossiers", totalDossiers);
        stats.put("pendingDossiers", pendingDossiers);
        stats.put("inReviewDossiers", inReviewDossiers);
        stats.put("approvedDossiers", approvedDossiers);
        stats.put("rejectedDossiers", rejectedDossiers);
        
        dashboard.put("statistics", stats);
        
        // Dossiers en attente
        List<VisaDossier> pending = allDossiers.stream()
                .filter(d -> d.getDossierStatus() == DossierStatus.SUBMITTED)
                .collect(Collectors.toList());
        // Initialiser les relations lazy pour éviter les erreurs de sérialisation
        for (VisaDossier dossier : pending) {
            if (dossier.getOwner() != null) {
                Hibernate.initialize(dossier.getOwner());
            }
        }
        dashboard.put("pendingDossiers", pending);
        
        // Dossiers en révision
        List<VisaDossier> inReview = allDossiers.stream()
                .filter(d -> d.getDossierStatus() == DossierStatus.IN_REVIEW)
                .collect(Collectors.toList());
        // Initialiser les relations lazy pour éviter les erreurs de sérialisation
        for (VisaDossier dossier : inReview) {
            if (dossier.getOwner() != null) {
                Hibernate.initialize(dossier.getOwner());
            }
        }
        dashboard.put("inReviewDossiers", inReview);
        
        return dashboard;
    }

    /**
     * Récupère tous les dossiers des étudiants assignés à l'agent via PremiumAssignment
     * L'agent ne voit que les dossiers des étudiants qui lui sont assignés par l'admin
     * Une fois approuvés, les dossiers restent visibles dans l'espace personnel de l'agent
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAllDossiers(User agent) {
        // Récupérer toutes les assignations actives de cet agent
        List<PremiumAssignment> assignments = premiumAssignmentRepository.findActiveByAgent(agent);
        
        if (assignments.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Récupérer tous les dossiers de ces étudiants qui sont assignés à cet agent
        // On filtre pour ne garder que les dossiers où l'agent assigné correspond
        List<VisaDossier> allDossiers = new ArrayList<>();
        for (PremiumAssignment assignment : assignments) {
            User student = assignment.getStudent();
            List<VisaDossier> studentDossiers = visaDossierRepository.findByOwner(student);
            // Filtrer pour ne garder que les dossiers assignés à cet agent
            List<VisaDossier> assignedDossiers = studentDossiers.stream()
                    .filter(d -> d.getAssignedAgent() != null && d.getAssignedAgent().getId().equals(agent.getId()))
                    .collect(Collectors.toList());
            
            // Initialiser les relations lazy pour éviter les erreurs de sérialisation
            for (VisaDossier dossier : assignedDossiers) {
                // Forcer l'initialisation de la relation owner avec Hibernate
                if (dossier.getOwner() != null) {
                    Hibernate.initialize(dossier.getOwner());
                }
            }
            
            allDossiers.addAll(assignedDossiers);
        }
        
        return allDossiers;
    }

    /**
     * Récupère tous les dossiers assignés à l'agent
     * L'agent ne voit que les dossiers des étudiants qui lui sont assignés par l'admin
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAssignedDossiers(User agent) {
        return getAllDossiers(agent);
    }

    /**
     * Récupère les dossiers assignés à l'agent avec un statut spécifique
     * L'agent ne voit que les dossiers des étudiants qui lui sont assignés par l'admin
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getDossiersByStatus(User agent, DossierStatus status) {
        List<VisaDossier> allDossiers = getAllDossiers(agent);
        return allDossiers.stream()
                .filter(d -> d.getDossierStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les dossiers traités (approuvés ou rejetés) assignés à l'agent
     * L'agent ne voit que les dossiers des étudiants qui lui sont assignés par l'admin
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getProcessedDossiers(User agent) {
        List<VisaDossier> allDossiers = getAllDossiers(agent);
        return allDossiers.stream()
                .filter(d -> d.getDossierStatus() == DossierStatus.APPROVED || d.getDossierStatus() == DossierStatus.REJECTED)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les dossiers disponibles (non assignés) que l'agent peut s'assigner
     * DÉSACTIVÉ: L'agent ne peut plus s'auto-assigner des dossiers.
     * Seul l'admin peut assigner un étudiant à un agent via PremiumAssignment.
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAvailableDossiers() {
        // Retourner une liste vide car l'auto-assignation n'est plus autorisée
        return new ArrayList<>();
    }

    /**
     * Assigne un dossier à l'agent (auto-assignation)
     * DÉSACTIVÉ: L'agent ne peut plus s'auto-assigner des dossiers.
     * Seul l'admin peut assigner un étudiant à un agent via PremiumAssignment.
     * Les dossiers sont automatiquement assignés à l'agent lors de l'assignation premium.
     */
    @Transactional
    public VisaDossier assignDossierToAgent(Long dossierId, User agent) {
        throw new RuntimeException("L'auto-assignation de dossiers n'est plus autorisée. Seul l'administrateur peut assigner un étudiant à un agent.");
    }

    /**
     * Met un dossier en révision
     * Permet aux agents assignés et aux administrateurs de mettre un dossier en révision
     */
    @Transactional
    public VisaDossier reviewDossier(Long dossierId, User agent) {
        System.out.println("=== DEBUG: Tentative de mise en révision du dossier " + dossierId + " par l'utilisateur " + agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut actuel: " + dossier.getDossierStatus() + " ===");
        
        // Vérifier que le dossier est assigné à cet agent OU que l'utilisateur est un administrateur
        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        boolean isAssignedToAgent = dossier.getAssignedAgent() != null && dossier.getAssignedAgent().getId().equals(agent.getId());
        
        if (!isAdmin && !isAssignedToAgent) {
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
        
        // Initialiser les relations lazy pour éviter les erreurs de sérialisation
        if (savedDossier.getOwner() != null) {
            Hibernate.initialize(savedDossier.getOwner());
        }
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            notificationService.createNotification(
                student,
                it.vistafamiglia.notification.entity.Notification.NotificationType.DOSSIER_IN_REVIEW,
                "Dossier en Révision",
                "Votre dossier " + savedDossier.getDossierNumber() + " est maintenant en cours de révision par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ".",
                "{\"dossierId\": " + savedDossier.getId() + ", \"agentId\": " + agent.getId() + "}"
            );
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la création de la notification: " + e.getMessage() + " ===");
            // Ne pas bloquer la mise en révision si la notification échoue
        }
        
        return savedDossier;
    }

    /**
     * Approuve un dossier
     * Permet aux agents assignés et aux administrateurs d'approuver un dossier
     */
    @Transactional
    public VisaDossier approveDossier(Long dossierId, User agent) {
        System.out.println("=== DEBUG: Tentative d'approbation du dossier " + dossierId + " par l'utilisateur " + agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut actuel: " + dossier.getDossierStatus() + " ===");
        
        // Vérifier que le dossier est assigné à cet agent OU que l'utilisateur est un administrateur
        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        boolean isAssignedToAgent = dossier.getAssignedAgent() != null && dossier.getAssignedAgent().getId().equals(agent.getId());
        
        if (!isAdmin && !isAssignedToAgent) {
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
        
        // Initialiser les relations lazy pour éviter les erreurs de sérialisation
        if (savedDossier.getOwner() != null) {
            Hibernate.initialize(savedDossier.getOwner());
        }
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            System.out.println("=== DEBUG: Création de notification pour l'étudiant " + student.getEmail() + " (ID: " + student.getId() + ") ===");
            System.out.println("=== DEBUG: Type de notification: DOSSIER_APPROVED ===");
            System.out.println("=== DEBUG: Numéro de dossier: " + savedDossier.getDossierNumber() + " ===");
            
            it.vistafamiglia.notification.entity.Notification notification = notificationService.createNotification(
                student,
                it.vistafamiglia.notification.entity.Notification.NotificationType.DOSSIER_APPROVED,
                "Dossier Approuvé",
                "Félicitations ! Votre dossier " + savedDossier.getDossierNumber() + " a été approuvé par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ".",
                "{\"dossierId\": " + savedDossier.getId() + ", \"agentId\": " + agent.getId() + "}"
            );
            
            System.out.println("=== DEBUG: Notification créée avec succès - ID: " + notification.getId() + ", Type: " + notification.getType() + ", IsRead: " + notification.getIsRead() + " ===");
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la création de la notification: " + e.getMessage() + " ===");
            e.printStackTrace();
            // Ne pas bloquer l'approbation si la notification échoue
        }
        
        return savedDossier;
    }

    /**
     * Rejette un dossier avec une raison
     * Permet aux agents assignés et aux administrateurs de rejeter un dossier
     */
    @Transactional
    public VisaDossier rejectDossier(Long dossierId, String reason, User agent) {
        System.out.println("=== DEBUG: Tentative de rejet du dossier " + dossierId + " par l'utilisateur " + agent.getEmail() + " avec raison: " + reason);
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut actuel: " + dossier.getDossierStatus() + " ===");
        
        // Vérifier que le dossier est assigné à cet agent OU que l'utilisateur est un administrateur
        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        boolean isAssignedToAgent = dossier.getAssignedAgent() != null && dossier.getAssignedAgent().getId().equals(agent.getId());
        
        if (!isAdmin && !isAssignedToAgent) {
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
        
        // Initialiser les relations lazy pour éviter les erreurs de sérialisation
        if (savedDossier.getOwner() != null) {
            Hibernate.initialize(savedDossier.getOwner());
        }
        
        // Créer une notification pour l'étudiant
        try {
            User student = savedDossier.getOwner();
            notificationService.createNotification(
                student,
                it.vistafamiglia.notification.entity.Notification.NotificationType.DOSSIER_REJECTED,
                "Dossier Rejeté",
                "Votre dossier " + savedDossier.getDossierNumber() + " a été rejeté par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ". Raison: " + reason,
                "{\"dossierId\": " + savedDossier.getId() + ", \"agentId\": " + agent.getId() + ", \"reason\": \"" + reason + "\"}"
            );
        } catch (Exception e) {
            System.out.println("=== DEBUG: Erreur lors de la création de la notification: " + e.getMessage() + " ===");
            // Ne pas bloquer le rejet si la notification échoue
        }
        
        return savedDossier;
    }

    /**
     * Récupère les détails d'un dossier
     * L'agent ne peut accéder qu'aux dossiers des étudiants qui lui sont assignés par l'admin via PremiumAssignment
     * L'administrateur peut accéder à tous les dossiers, même ceux assignés à un agent
     */
    @Transactional(readOnly = true)
    public VisaDossier getDossierDetails(Long dossierId, User agent) {
        System.out.println("=== DEBUG: Récupération des détails du dossier " + dossierId + " par l'utilisateur " + agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        // Initialiser les relations lazy pour éviter les erreurs de sérialisation
        if (dossier.getOwner() != null) {
            Hibernate.initialize(dossier.getOwner());
        }

        System.out.println("=== DEBUG: Dossier trouvé - ID: " + dossier.getId() + ", Statut: " + dossier.getDossierStatus() + ", Propriétaire: " + dossier.getOwner().getEmail() + " ===");

        // Si l'utilisateur est un administrateur, autoriser l'accès à tous les dossiers
        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        if (isAdmin) {
            System.out.println("=== DEBUG: Accès autorisé aux détails du dossier " + dossierId + " (administrateur) ===");
            return dossier;
        }

        // Pour les agents, vérifier que le propriétaire du dossier est un étudiant assigné à cet agent via PremiumAssignment
        User dossierOwner = dossier.getOwner();
        List<PremiumAssignment> assignments = premiumAssignmentRepository.findActiveByAgent(agent);
        
        boolean isStudentAssigned = assignments.stream()
                .anyMatch(assignment -> assignment.getStudent().getId().equals(dossierOwner.getId()));
        
        if (!isStudentAssigned) {
            throw new RuntimeException("Ce dossier n'est pas accessible. L'étudiant propriétaire n'est pas assigné à cet agent.");
        }
        
        // Vérifier que le dossier est assigné à cet agent
        if (dossier.getAssignedAgent() == null || !dossier.getAssignedAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("Ce dossier n'est pas assigné à cet agent");
        }
        
        // Accès autorisé
        System.out.println("=== DEBUG: Accès autorisé aux détails du dossier " + dossierId + " ===");
        return dossier;
    }
}