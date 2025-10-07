package it.vistafamiglia.agent.service;

import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.document.repository.DocumentRepository;
import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * Service de gestion des fonctionnalités agent VisApp.
 * 
 * Ce service implémente les fonctionnalités principales de l'agent :
 * - Accompagnement des étudiants
 * - Validation des dossiers
 * - Suivi des procédures
 * - Gestion des documents
 */
@Service
@RequiredArgsConstructor
public class AgentService {

    private final VisaDossierRepository dossierRepository;
    private final DocumentRepository documentRepository;
    private final DocumentService documentService;
    private final DossierService dossierService;

    /**
     * Récupère tous les dossiers assignés à un agent
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAssignedDossiers(User agent) {
        // Pour l'instant, tous les agents peuvent voir tous les dossiers
        // TODO: Implémenter l'assignation spécifique d'agents
        return dossierRepository.findAll();
    }

    /**
     * Récupère les dossiers en attente de traitement
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getPendingDossiers() {
        return dossierRepository.findByDossierStatus(it.vistafamiglia.dossier.entity.DossierStatus.SUBMITTED);
    }

    /**
     * Récupère les dossiers en cours de révision
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getInReviewDossiers() {
        return dossierRepository.findByDossierStatus(it.vistafamiglia.dossier.entity.DossierStatus.IN_REVIEW);
    }

    /**
     * Récupère tous les dossiers traités par l'agent (approuvés et rejetés)
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getProcessedDossiers() {
        return dossierRepository.findByDossierStatusIn(
            List.of(
                it.vistafamiglia.dossier.entity.DossierStatus.APPROVED,
                it.vistafamiglia.dossier.entity.DossierStatus.REJECTED
            )
        );
    }

    /**
     * Récupère tous les dossiers (tous statuts)
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAllDossiers() {
        return dossierRepository.findAll();
    }

    /**
     * Récupère les statistiques de l'agent
     */
    @Transactional
    public Map<String, Object> getAgentStats(User agent) {
        Map<String, Object> stats = new HashMap<>();
        
        // Utiliser tous les dossiers pour les statistiques, pas seulement ceux assignés
        List<VisaDossier> allDossiers = dossierRepository.findAll();
        List<VisaDossier> pendingDossiers = getPendingDossiers();
        List<VisaDossier> inReviewDossiers = getInReviewDossiers();
        
        // Debug logs pour vérifier les statistiques
        System.out.println("=== DEBUG: Calcul des statistiques agent ===");
        System.out.println("Total dossiers: " + allDossiers.size());
        System.out.println("Dossiers en attente: " + pendingDossiers.size());
        System.out.println("Dossiers en révision: " + inReviewDossiers.size());
        
        long completedCount = allDossiers.stream()
            .filter(d -> d.getDossierStatus() == it.vistafamiglia.dossier.entity.DossierStatus.APPROVED)
            .count();
        long rejectedCount = allDossiers.stream()
            .filter(d -> d.getDossierStatus() == it.vistafamiglia.dossier.entity.DossierStatus.REJECTED)
            .count();
            
        System.out.println("Dossiers approuvés: " + completedCount);
        System.out.println("Dossiers rejetés: " + rejectedCount);
        
        // Afficher le statut de chaque dossier pour debug
        allDossiers.forEach(d -> {
            System.out.println("Dossier " + d.getId() + " - Statut: " + d.getDossierStatus() + 
                             (d.getRejectionReason() != null ? " - Motif: " + d.getRejectionReason() : ""));
        });
        
        // CORRECTION DIRECTE : Si un dossier a un motif de rejet, il doit être REJECTED
        for (VisaDossier dossier : allDossiers) {
            if (dossier.getRejectionReason() != null && !dossier.getRejectionReason().trim().isEmpty() 
                && dossier.getDossierStatus() != DossierStatus.REJECTED) {
                
                System.out.println("=== CORRECTION: Dossier " + dossier.getId() + " - Statut: " + dossier.getDossierStatus() + 
                                 " -> REJECTED (motif: " + dossier.getRejectionReason() + ") ===");
                
                dossier.setDossierStatus(DossierStatus.REJECTED);
                dossier.setUpdatedAt(Instant.now());
                dossierRepository.save(dossier);
            }
        }
        
        // Recalculer les statistiques après correction
        allDossiers = dossierRepository.findAll();
        completedCount = allDossiers.stream()
            .filter(d -> d.getDossierStatus() == DossierStatus.APPROVED)
            .count();
        rejectedCount = allDossiers.stream()
            .filter(d -> d.getDossierStatus() == DossierStatus.REJECTED)
            .count();
        
        stats.put("totalDossiers", allDossiers.size());
        stats.put("pendingDossiers", pendingDossiers.size());
        stats.put("inReviewDossiers", inReviewDossiers.size());
        stats.put("completedDossiers", completedCount);
        stats.put("rejectedDossiers", rejectedCount);
        
        return stats;
    }

    /**
     * Assigne un dossier à un agent
     */
    @Transactional
    public void assignDossierToAgent(Long dossierId, User agent) {
        VisaDossier dossier = dossierService.get(dossierId);
        // TODO: Implémenter l'assignation dans la base de données
        // Pour l'instant, on met juste le dossier en révision
        dossier.setDossierStatus(it.vistafamiglia.dossier.entity.DossierStatus.IN_REVIEW);
        dossier.setUpdatedAt(Instant.now());
        dossierRepository.save(dossier);
    }

    /**
     * Récupère les documents en attente de vérification
     */
    @Transactional(readOnly = true)
    public List<Document> getDocumentsPendingVerification() {
        return documentRepository.findAll().stream()
            .filter(doc -> doc.getVerificationStatus() == it.vistafamiglia.document.entity.DocVerificationStatus.UPLOADED)
            .toList();
    }

    /**
     * Récupère les documents en cours de révision
     */
    @Transactional(readOnly = true)
    public List<Document> getDocumentsInReview() {
        return documentRepository.findAll().stream()
            .filter(doc -> doc.getVerificationStatus() == it.vistafamiglia.document.entity.DocVerificationStatus.IN_REVIEW)
            .toList();
    }
}
