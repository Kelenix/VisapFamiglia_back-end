package it.vistafamiglia.agent.service;

import it.vistafamiglia.document.dto.DocumentResponse;
import it.vistafamiglia.document.entity.DocVerificationStatus;
import it.vistafamiglia.document.mapper.DocumentMapper;
import it.vistafamiglia.document.repository.DocumentRepository;
import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.notification.entity.PremiumAssignment;
import it.vistafamiglia.notification.repository.PremiumAssignmentRepository;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AgentService {

    private final VisaDossierRepository visaDossierRepository;
    private final NotificationService notificationService;
    private final PremiumAssignmentRepository premiumAssignmentRepository;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final DossierService dossierService;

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
        // Source 1 : dossiers directement assignés à l'agent (champ assignedAgent)
        List<VisaDossier> directlyAssigned = visaDossierRepository.findByAssignedAgent(agent);

        // Source 2 : dossiers des étudiants liés à cet agent via PremiumAssignment
        List<PremiumAssignment> premiumAssignments = premiumAssignmentRepository.findActiveByAgent(agent);
        List<VisaDossier> premiumDossiers = new ArrayList<>();
        for (PremiumAssignment assignment : premiumAssignments) {
            User student = assignment.getStudent();
            if (student == null) continue;
            premiumDossiers.addAll(visaDossierRepository.findByOwner(student));
        }

        // Fusionner les deux sources sans doublons
        Map<UUID, VisaDossier> merged = new HashMap<>();
        for (VisaDossier d : directlyAssigned) {
            if (d.getOwner() != null)        Hibernate.initialize(d.getOwner());
            if (d.getAssignedAgent() != null) Hibernate.initialize(d.getAssignedAgent());
            merged.put(d.getId(), d);
        }
        for (VisaDossier d : premiumDossiers) {
            if (d.getOwner() != null)        Hibernate.initialize(d.getOwner());
            if (d.getAssignedAgent() != null) Hibernate.initialize(d.getAssignedAgent());
            merged.put(d.getId(), d);
        }

        log.debug("Agent {} — {} dossier(s) directs + {} via premium = {} total",
                agent.getEmail(), directlyAssigned.size(), premiumDossiers.size(), merged.size());

        return new ArrayList<>(merged.values());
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

    // NOTE: getAvailableDossiers() et assignDossierToAgent() ont été retirés.
    // Seul l'admin peut assigner un étudiant à un agent (AdminService.assignDossierToAgent).

    /**
     * Récupère les documents associés aux dossiers accessibles par l'agent, filtrés par statut.
     * Utilisé pour les endpoints /documents/pending (UPLOADED) et /documents/in-review (IN_REVIEW).
     *
     * @param agent  L'agent authentifié
     * @param status Le statut de vérification à filtrer
     * @return Liste des DocumentResponse correspondants
     */
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsForAgent(User agent, DocVerificationStatus status) {
        List<VisaDossier> dossiers = getAllDossiers(agent);
        if (dossiers.isEmpty()) {
            return Collections.emptyList();
        }
        List<UUID> dossierIds = dossiers.stream().map(VisaDossier::getId).collect(Collectors.toList());
        return documentRepository.findByDossierIdsAndStatus(dossierIds, status.name())
                .stream()
                .map(documentMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Met un dossier en révision
     * Permet aux agents assignés et aux administrateurs de mettre un dossier en révision
     */
    @Transactional
    public VisaDossier reviewDossier(UUID dossierId, User agent) {
        log.debug("Tentative de mise en révision du dossier {} par l'utilisateur {}", dossierId, agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));
        
        log.debug("Dossier trouvé - ID: {}, Statut actuel: {}", dossier.getId(), dossier.getDossierStatus());

        // Vérifier que le dossier est assigné à cet agent OU que l'utilisateur est un administrateur
        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        boolean isAssignedToAgent = dossier.getAssignedAgent() != null && dossier.getAssignedAgent().getId().equals(agent.getId());

        // Vérifier également l'accès via PremiumAssignment
        boolean isPremiumAssigned = false;
        if (!isAdmin && !isAssignedToAgent && dossier.getOwner() != null) {
            isPremiumAssigned = premiumAssignmentRepository.findActiveByAgent(agent).stream()
                    .anyMatch(a -> a.getStudent().getId().equals(dossier.getOwner().getId()));
        }

        if (!isAdmin && !isAssignedToAgent && !isPremiumAssigned) {
            throw new RuntimeException("Ce dossier n'est pas assigné à cet agent");
        }

        // Vérifier que le dossier est en statut SUBMITTED
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED) {
            throw new RuntimeException("Ce dossier ne peut pas être mis en révision dans son état actuel. Statut actuel: " + dossier.getDossierStatus());
        }

        dossier.setDossierStatus(DossierStatus.IN_REVIEW);
        dossier.setUpdatedAt(Instant.now());

        VisaDossier savedDossier = visaDossierRepository.save(dossier);
        log.debug("Dossier mis en révision avec succès - Statut: {}", savedDossier.getDossierStatus());
        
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
                "{\"dossierId\": \"" + savedDossier.getId() + "\", \"agentId\": \"" + agent.getId() + "\"}"
            );
        } catch (Exception e) {
            log.warn("Erreur lors de la création de la notification: {}", e.getMessage());
            // Ne pas bloquer la mise en révision si la notification échoue
        }

        return savedDossier;
    }

    /**
     * Approuve un dossier — délègue la logique core à DossierService.
     * Permet aux agents assignés et aux administrateurs d'approuver un dossier.
     */
    @Transactional
    public VisaDossier approveDossier(UUID dossierId, User agent) {
        log.debug("Approbation du dossier {} par l'utilisateur {}", dossierId, agent.getEmail());

        // Vérification d'ownership avant de déléguer
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        boolean isAssignedToAgent = dossier.getAssignedAgent() != null
                && dossier.getAssignedAgent().getId().equals(agent.getId());

        // Vérifier également l'accès via PremiumAssignment
        boolean isPremiumAssigned = false;
        if (!isAdmin && !isAssignedToAgent && dossier.getOwner() != null) {
            isPremiumAssigned = premiumAssignmentRepository.findActiveByAgent(agent).stream()
                    .anyMatch(a -> a.getStudent().getId().equals(dossier.getOwner().getId()));
        }

        if (!isAdmin && !isAssignedToAgent && !isPremiumAssigned) {
            throw new RuntimeException("Ce dossier n'est pas assigné à cet agent");
        }

        // Délègue le changement de statut + historique + archivage documents
        dossierService.approve(dossierId);

        // Recharge après la transaction interne
        VisaDossier savedDossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé après approbation"));
        Hibernate.initialize(savedDossier.getOwner());

        // Notification agent-specific
        try {
            User student = savedDossier.getOwner();
            notificationService.createNotification(
                student,
                it.vistafamiglia.notification.entity.Notification.NotificationType.DOSSIER_APPROVED,
                "Dossier Approuvé",
                "Félicitations ! Votre dossier " + savedDossier.getDossierNumber() + " a été approuvé par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ".",
                "{\"dossierId\": \"" + savedDossier.getId() + "\", \"agentId\": \"" + agent.getId() + "\"}"
            );
        } catch (Exception e) {
            log.warn("Erreur lors de la notification d'approbation: {}", e.getMessage());
        }

        log.debug("Dossier {} approuvé avec succès via AgentService", dossierId);
        return savedDossier;
    }

    /**
     * Rejette un dossier avec une raison — délègue la logique core à DossierService.
     * Permet aux agents assignés et aux administrateurs de rejeter un dossier.
     */
    @Transactional
    public VisaDossier rejectDossier(UUID dossierId, String reason, User agent) {
        log.debug("Rejet du dossier {} par l'utilisateur {} — raison: {}", dossierId, agent.getEmail(), reason);

        // Vérification d'ownership avant de déléguer
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        boolean isAssignedToAgent = dossier.getAssignedAgent() != null
                && dossier.getAssignedAgent().getId().equals(agent.getId());

        boolean isPremiumAssigned = false;
        if (!isAdmin && !isAssignedToAgent && dossier.getOwner() != null) {
            isPremiumAssigned = premiumAssignmentRepository.findActiveByAgent(agent).stream()
                    .anyMatch(a -> a.getStudent().getId().equals(dossier.getOwner().getId()));
        }

        if (!isAdmin && !isAssignedToAgent && !isPremiumAssigned) {
            throw new RuntimeException("Ce dossier n'est pas assigné à cet agent");
        }

        // Délègue le changement de statut + historique + archivage documents
        dossierService.reject(dossierId, reason);

        // Recharge après la transaction interne
        VisaDossier savedDossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé après rejet"));
        Hibernate.initialize(savedDossier.getOwner());

        // Notification agent-specific
        try {
            User student = savedDossier.getOwner();
            notificationService.createNotification(
                student,
                it.vistafamiglia.notification.entity.Notification.NotificationType.DOSSIER_REJECTED,
                "Dossier Rejeté",
                "Votre dossier " + savedDossier.getDossierNumber() + " a été rejeté par l'agent " + agent.getFirstName() + " " + agent.getLastName() + ". Raison: " + reason,
                "{\"dossierId\": \"" + savedDossier.getId() + "\", \"agentId\": \"" + agent.getId() + "\", \"reason\": \"" + reason.replace("\"", "\\\"") + "\"}"
            );
        } catch (Exception e) {
            log.warn("Erreur lors de la notification de rejet: {}", e.getMessage());
        }

        log.debug("Dossier {} rejeté avec succès via AgentService", dossierId);
        return savedDossier;
    }

    /**
     * Récupère les détails d'un dossier
     * L'agent ne peut accéder qu'aux dossiers des étudiants qui lui sont assignés par l'admin via PremiumAssignment
     * L'administrateur peut accéder à tous les dossiers, même ceux assignés à un agent
     */
    @Transactional(readOnly = true)
    public VisaDossier getDossierDetails(UUID dossierId, User agent) {
        log.debug("Récupération des détails du dossier {} par l'utilisateur {}", dossierId, agent.getEmail());
        
        VisaDossier dossier = visaDossierRepository.findById(dossierId)
                .orElseThrow(() -> new RuntimeException("Dossier non trouvé"));

        // Initialiser les relations lazy pour éviter les erreurs de sérialisation
        if (dossier.getOwner() != null) {
            Hibernate.initialize(dossier.getOwner());
        }

        log.debug("Dossier trouvé - ID: {}, Statut: {}, Propriétaire: {}", dossier.getId(), dossier.getDossierStatus(), dossier.getOwner().getEmail());

        // Si l'utilisateur est un administrateur, autoriser l'accès à tous les dossiers
        boolean isAdmin = agent.getRoles().contains(RoleName.ROLE_ADMIN);
        if (isAdmin) {
            log.debug("Accès autorisé aux détails du dossier {} (administrateur)", dossierId);
            return dossier;
        }

        // Pour les agents, vérifier que le dossier est accessible via l'une de ces sources :
        // 1. Le dossier est directement assigné à cet agent (champ assignedAgent)
        boolean isDirectlyAssigned = dossier.getAssignedAgent() != null
                && dossier.getAssignedAgent().getId().equals(agent.getId());

        // 2. Le propriétaire du dossier est un étudiant assigné à cet agent via PremiumAssignment
        boolean isStudentAssigned = false;
        if (!isDirectlyAssigned) {
            User dossierOwner = dossier.getOwner();
            List<PremiumAssignment> assignments = premiumAssignmentRepository.findActiveByAgent(agent);
            isStudentAssigned = assignments.stream()
                    .anyMatch(assignment -> assignment.getStudent().getId().equals(dossierOwner.getId()));
        }

        if (!isDirectlyAssigned && !isStudentAssigned) {
            throw new RuntimeException("Ce dossier n'est pas accessible. Il n'est ni assigné à cet agent, ni lié via un étudiant premium.");
        }

        // Accès autorisé
        log.debug("Accès autorisé aux détails du dossier {} (directAssigned={}, premiumAssigned={})",
                dossierId, isDirectlyAssigned, isStudentAssigned);
        return dossier;
    }
}