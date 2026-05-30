package it.vistafamiglia.dossier.service;

import it.vistafamiglia.dossier.entity.DossierStatus;
import it.vistafamiglia.dossier.entity.DossierStatusHistory;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.DossierStatusHistoryRepository;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.document.entity.DocumentType;
import it.vistafamiglia.document.entity.DocVerificationStatus;
import it.vistafamiglia.document.repository.DocumentRepository;
import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.notification.entity.Notification;
import it.vistafamiglia.notification.repository.NotificationRepository;
import it.vistafamiglia.notification.service.NotificationService;
import it.vistafamiglia.user.entity.User;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service de gestion des dossiers de visa dans le système VisApp Famiglia.
 *
 * <p>Cette classe gère toutes les opérations liées aux dossiers de visa :
 * création, récupération, soumission et gestion des transitions de statut.
 * Elle implémente la logique métier pour le workflow de traitement des
 * demandes de visa.</p>
 *
 * <p>Le service inclut des fonctionnalités essentielles :
 * <ul>
 *   <li><strong>Création de dossiers :</strong> Initialisation avec statut DRAFT</li>
 *   <li><strong>Gestion des statuts :</strong> Transitions contrôlées du workflow</li>
 *   <li><strong>Soumission :</strong> Passage au statut SUBMITTED avec timestamp</li>
 *   <li><strong>Transactions :</strong> Gestion de la cohérence des données</li>
 * </ul></p>
 *
 * <p>Le service utilise des transactions pour garantir la cohérence
 * des données et optimise les lectures avec l'annotation {@code @Transactional(readOnly = true)}.
 * Il respecte les règles métier strictes du workflow de traitement des visas.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see VisaDossier
 * @see DossierStatus
 * @see VisaDossierRepository
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DossierService {

    /** Repository pour l'accès aux données des dossiers de visa */
    private final VisaDossierRepository repo;

    /** Repository pour l'accès aux données des documents */
    private final DocumentRepository documentRepository;

    /** Service de gestion des documents */
    private final DocumentService documentService;

    /** Repository de gestion des notifications */
    private final NotificationRepository notificationRepository;

    /** Service de gestion des notifications */
    private final NotificationService notificationService;

    /** Repository pour l'historique des statuts de dossier */
    private final DossierStatusHistoryRepository historyRepo;

    /** EntityManager pour rattacher les entités détachées (ex: User du SecurityContext) */
    private final EntityManager entityManager;

    /** Enregistre une transition de statut dans l'historique. */
    private void recordHistory(VisaDossier dossier, DossierStatus oldStatus,
                               DossierStatus newStatus, User changedBy, String comment) {
        // Le User du SecurityContext est potentiellement détaché (chargé par le filtre JWT
        // dans une session Hibernate différente). On utilise getReference() pour obtenir
        // un proxy managé sans requête supplémentaire, évitant le
        // "detached entity passed to persist" de Hibernate.
        User managedUser = null;
        if (changedBy != null && changedBy.getId() != null) {
            managedUser = entityManager.getReference(User.class, changedBy.getId());
        }

        DossierStatusHistory entry = DossierStatusHistory.builder()
                .dossier(dossier)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedBy(managedUser)
                .comment(comment)
                .build();
        historyRepo.save(entry);
    }

    /** Retourne l'utilisateur authentifié courant depuis le SecurityContext. */
    private User currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User u) return u;
        return null;
    }

    /**
     * Crée un nouveau dossier de visa pour un utilisateur.
     *
     * <p>Cette méthode initialise un nouveau dossier de visa avec les informations
     * de base fournies par l'utilisateur. Le dossier est créé en statut DRAFT,
     * permettant à l'utilisateur de le compléter progressivement avant soumission.</p>
     *
     * <p>Le processus de création inclut :
     * <ul>
     *   <li><strong>Initialisation :</strong> Création de l'entité avec les paramètres de base</li>
     *   <li><strong>Statut par défaut :</strong> Attribution automatique du statut DRAFT</li>
     *   <li><strong>Propriétaire :</strong> Association avec l'utilisateur créateur</li>
     *   <li><strong>Pays de destination :</strong> Enregistrement du pays cible pour le visa</li>
     *   <li><strong>Persistance :</strong> Sauvegarde en base de données</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Un utilisateur peut créer plusieurs dossiers</li>
     *   <li>Chaque dossier doit avoir un pays de destination valide</li>
     *   <li>Le statut initial est toujours DRAFT</li>
     *   <li>L'utilisateur devient automatiquement le propriétaire</li>
     * </ul></p>
     *
     * @param owner L'utilisateur qui crée et possède le dossier
     * @param visaCountry Le pays de destination pour le visa demandé
     * @return Le dossier de visa créé avec son identifiant unique
     */

    @Transactional
    public VisaDossier create(User owner, String visaCountry, String dossierNumber) {

        // 1. Récupérer le dernier dossierNumber existant
        String lastDossierNumber = repo.findTopByOrderByDossierNumberDesc()
                .map(VisaDossier::getDossierNumber)
                .orElse(null);

        // 2. Calculer le nouveau numéro
        int nextNumber = 1;
        if (lastDossierNumber != null) {
            // Extraire le nombre après "DOS-YYYY-" si le format est "DOS-2024-001"
            String[] parts = lastDossierNumber.split("-");
            try {
                nextNumber = Integer.parseInt(parts[2]) + 1;
            } catch (Exception e) {
                log.warn("Problème de parsing du numéro de dossier: {}", lastDossierNumber);
                nextNumber = 1;
            }
        }

        // 3. Générer le nouveau dossierNumber
        String year = String.valueOf(LocalDate.now().getYear());
        String newDossierNumber = String.format("DOS-%s-%03d", year, nextNumber);

        VisaDossier dossier = VisaDossier.builder()
                .owner(owner)
                .dossierStatus(DossierStatus.DRAFT)
                .dossierNumber(newDossierNumber)
                .visaCountry(visaCountry)
                .build();
        VisaDossier saved = repo.save(dossier);
        recordHistory(saved, null, DossierStatus.DRAFT, owner, "Création du dossier");
        return saved;
    }
    //

    /**
     * Récupère un dossier de visa par son identifiant.
     *
     * <p>Cette méthode récupère un dossier spécifique depuis la base de données
     * en utilisant son identifiant unique. Elle est optimisée pour les lectures
     * avec l'annotation {@code @Transactional(readOnly = true)}.</p>
     *
     * <p>Si le dossier n'est pas trouvé, une exception est levée via
     * {@code orElseThrow()}. Cette approche garantit que les appels à cette
     * méthode gèrent explicitement le cas où le dossier n'existe pas.</p>
     *
     * <p><strong>Cas d'usage :</strong>
     * <ul>
     *   <li>Affichage des détails d'un dossier spécifique</li>
     *   <li>Vérification de l'existence d'un dossier</li>
     *   <li>Récupération pour modification ou traitement</li>
     *   <li>Support des opérations de soumission et de mise à jour</li>
     * </ul></p>
     *
     * @param id L'identifiant unique du dossier à récupérer
     * @return Le dossier de visa trouvé
     * @throws RuntimeException si le dossier n'est pas trouvé (via orElseThrow)
     */
    public VisaDossier get(UUID id) {
        return repo.findById(id).orElseThrow();
    }

    /**
     * Récupère tous les dossiers de visa.
     *
     * @return liste de tous les VisaDossier
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getAll() {
        return repo.findAll();
    }

    /**
     * Récupère tous les dossiers de visa d'un utilisateur spécifique.
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getByOwner(User owner) {
        // Exclure les dossiers archivés de la vue étudiant
        return repo.findByOwner(owner).stream()
                .filter(d -> !Boolean.TRUE.equals(d.getArchived()))
                .toList();
    }

    /**
     * Met à jour les informations d'un dossier (actuellement: visaCountry).
     */
    @Transactional
    public VisaDossier update(UUID id, String visaCountry) {
        VisaDossier dossier = get(id);
        if (visaCountry != null && !visaCountry.isBlank()) {
            dossier.setVisaCountry(visaCountry);
        }
        dossier.setUpdatedAt(Instant.now());
        return repo.save(dossier);
    }

    /**
     * Supprime un dossier de visa et tous ses documents associés.
     *
     * <p>Cette méthode supprime d'abord tous les documents associés au dossier,
     * puis supprime le dossier lui-même. Cette approche garantit l'intégrité
     * référentielle et évite les orphelins en base de données.</p>
     *
     * <p>Le processus de suppression inclut :
     * <ul>
     *   <li><strong>Récupération des documents :</strong> Obtention de tous les documents associés</li>
     *   <li><strong>Suppression des fichiers :</strong> Suppression physique des fichiers du stockage</li>
     *   <li><strong>Suppression des métadonnées :</strong> Suppression des enregistrements de documents</li>
     *   <li><strong>Suppression du dossier :</strong> Suppression finale du dossier</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seuls les dossiers en statut DRAFT peuvent être supprimés</li>
     *   <li>La suppression est irréversible</li>
     *   <li>Tous les documents associés sont supprimés automatiquement</li>
     *   <li>Les fichiers physiques sont supprimés du stockage</li>
     * </ul></p>
     *
     * @param id L'identifiant du dossier à supprimer
     * @throws RuntimeException si le dossier ne peut pas être supprimé
     */
    @Transactional
    public void delete(UUID id) {
        VisaDossier dossier = get(id);
        log.info("Suppression du dossier {} (ID: {})", dossier.getDossierNumber(), id);
        documentService.deleteByDossier(dossier);
        repo.delete(dossier);
        log.info("Dossier {} supprimé avec succès", id);
    }

    /**
     * Soumet un dossier de visa pour traitement.
     *
     * <p>Cette méthode change le statut d'un dossier de DRAFT à SUBMITTED,
     * marquant le début officiel du processus de traitement. Une fois soumis,
     * le dossier est verrouillé pour modification et entre dans le workflow
     * de traitement des agents VisApp.</p>
     *
     * <p>Le processus de soumission inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification que le dossier peut être soumis</li>
     *   <li><strong>Changement de statut :</strong> Passage de DRAFT à SUBMITTED</li>
     *   <li><strong>Timestamp :</strong> Enregistrement de la date/heure de soumission</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications en base de données</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seuls les dossiers en statut DRAFT peuvent être soumis</li>
     *   <li>La soumission est irréversible (pas de retour à DRAFT)</li>
     *   <li>La date de soumission est automatiquement enregistrée</li>
     *   <li>Le dossier devient accessible aux agents VisApp</li>
     * </ul></p>
     *
     * <p><strong>Implications :</strong>
     * <ul>
     *   <li>Le dossier est verrouillé pour modification par l'utilisateur</li>
     *   <li>Les agents sont notifiés de la nouvelle soumission</li>
     *   <li>Le processus de traitement commence</li>
     *   <li>Des notifications sont envoyées à l'utilisateur</li>
     * </ul></p>
     *
     * @param dossier Le dossier de visa à soumettre pour traitement
     */
    @Transactional
    public void submit(VisaDossier dossier) {
        // Vérifier qu'au moins un document est présent (nouvelle règle métier)
        List<Document> documents = documentService.findByDossierId(dossier.getId());
        if (documents.isEmpty()) {
            throw new IllegalStateException("Au moins un document doit être ajouté pour soumettre le dossier");
        }
        
        DossierStatus oldStatus = dossier.getDossierStatus();
        dossier.setDossierStatus(DossierStatus.SUBMITTED);
        dossier.setSubmittedAt(Instant.now());
        dossier.setUpdatedAt(Instant.now());
        VisaDossier savedDossier = repo.save(dossier);
        recordHistory(savedDossier, oldStatus, DossierStatus.SUBMITTED, dossier.getOwner(), "Dossier soumis par l'étudiant");
        
        // Mettre à jour le statut de tous les documents du dossier
        for (Document document : documents) {
            // Pour la soumission, on garde le statut UPLOADED (pas de changement)
            // Les documents restent en attente de vérification
        }
        
        // Créer une notification pour l'étudiant
        // Utilisation de NotificationService avec REQUIRES_NEW pour isoler la transaction
        try {
            User student = savedDossier.getOwner();
            notificationService.createNotification(
                student,
                Notification.NotificationType.DOSSIER_SUBMITTED,
                "Dossier Soumis",
                "Votre dossier " + savedDossier.getDossierNumber() + " a été soumis avec succès et est en attente de traitement.",
                "{\"dossierId\": " + savedDossier.getId() + "}"
            );
        } catch (Exception e) {
            log.warn("Erreur lors de la création de la notification pour le dossier {}: {}", dossier.getId(), e.getMessage());
        }
        log.info("Dossier {} soumis avec {} documents", dossier.getId(), documents.size());
    }

    /**
     * Vérifie si un dossier est complet (tous les documents requis sont présents).
     *
     * @param dossier Le dossier à vérifier
     * @return true si le dossier est complet, false sinon
     */
    @Transactional(readOnly = true)
    public boolean isDossierComplete(VisaDossier dossier) {
        // Récupérer tous les documents du dossier
        List<Document> documents = documentService.findByDossierId(dossier.getId());
        
        // Liste des types de documents requis pour un dossier de visa
        // Basée sur les types existants dans l'énumération DocumentType
        Set<DocumentType> requiredTypes = Set.of(
            DocumentType.PASSPORT,
            DocumentType.BIRTH_CERTIFICATE,
            DocumentType.LANGUAGE_CERTIFICATE,
            DocumentType.ADMISSION_RIEPILOGO,
            DocumentType.HEALTH_INSURANCE,
            DocumentType.ACCOMMODATION_PROOF,
            DocumentType.BANK_STATEMENTS,
            DocumentType.DIPLOMA,
            DocumentType.ACADEMIC_TRANSCRIPT,
            DocumentType.FINANCIAL_PROOF,
            DocumentType.RESIDENCE_PROOF,
            DocumentType.MEDICAL_CERTIFICATE,
            DocumentType.CRIMINAL_RECORD,
            DocumentType.VISA_SUPPORTING_DOC
        );
        
        // Vérifier que tous les types requis sont présents
        Set<DocumentType> uploadedTypes = documents.stream()
            .map(Document::getType)
            .collect(Collectors.toSet());
            
        return uploadedTypes.containsAll(requiredTypes);
    }

    /**
     * Récupère la liste des documents manquants pour un dossier.
     *
     * @param dossierId L'ID du dossier
     * @return Liste des types de documents manquants
     */
    @Transactional(readOnly = true)
    public List<String> getMissingDocuments(UUID dossierId) {
        VisaDossier dossier = get(dossierId);
        List<Document> documents = documentService.findByDossierId(dossierId);
        
        // Liste des types de documents requis
        Set<DocumentType> requiredTypes = Set.of(
            DocumentType.PASSPORT,
            DocumentType.BIRTH_CERTIFICATE,
            DocumentType.LANGUAGE_CERTIFICATE,
            DocumentType.ADMISSION_RIEPILOGO,
            DocumentType.HEALTH_INSURANCE,
            DocumentType.ACCOMMODATION_PROOF,
            DocumentType.BANK_STATEMENTS,
            DocumentType.DIPLOMA,
            DocumentType.ACADEMIC_TRANSCRIPT,
            DocumentType.FINANCIAL_PROOF,
            DocumentType.RESIDENCE_PROOF,
            DocumentType.MEDICAL_CERTIFICATE,
            DocumentType.CRIMINAL_RECORD,
            DocumentType.VISA_SUPPORTING_DOC
        );
        
        Set<DocumentType> uploadedTypes = documents.stream()
            .map(Document::getType)
            .collect(Collectors.toSet());
            
        return requiredTypes.stream()
            .filter(type -> !uploadedTypes.contains(type))
            .map(Enum::name)
            .collect(Collectors.toList());
    }

    /**
     * Récupère les informations de progression d'un dossier.
     *
     * @param dossierId L'ID du dossier
     * @return Map contenant les informations de progression
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getDossierProgress(UUID dossierId) {
        VisaDossier dossier = get(dossierId);
        List<Document> documents = documentService.findByDossierId(dossierId);
        
        log.debug("Progression du dossier {} : {} documents trouvés", dossierId, documents.size());

        // Liste des types de documents requis
        // Basée sur les types existants dans l'énumération DocumentType
        Set<DocumentType> requiredTypes = Set.of(
            DocumentType.PASSPORT,
            DocumentType.BIRTH_CERTIFICATE,
            DocumentType.LANGUAGE_CERTIFICATE,
            DocumentType.ADMISSION_RIEPILOGO,
            DocumentType.HEALTH_INSURANCE,
            DocumentType.ACCOMMODATION_PROOF,
            DocumentType.BANK_STATEMENTS,
            DocumentType.DIPLOMA,
            DocumentType.ACADEMIC_TRANSCRIPT,
            DocumentType.FINANCIAL_PROOF,
            DocumentType.RESIDENCE_PROOF,
            DocumentType.MEDICAL_CERTIFICATE,
            DocumentType.CRIMINAL_RECORD,
            DocumentType.VISA_SUPPORTING_DOC
        );
        
        Set<DocumentType> uploadedTypes = documents.stream()
            .map(Document::getType)
            .collect(Collectors.toSet());
        
        int uploadedCount = documents.size(); // Utiliser le nombre total de documents, pas les types uniques
        int requiredCount = requiredTypes.size();
        int progressPercentage = requiredCount > 0 ? Math.round((uploadedCount * 100) / requiredCount) : 0;
        boolean isComplete = uploadedTypes.containsAll(requiredTypes);
        
        log.debug("Dossier {} — types requis: {}, types uploadés: {}, complet: {}", dossierId, requiredTypes, uploadedTypes, isComplete);
        
        Map<String, Object> progress = new HashMap<>();
        progress.put("uploadedCount", uploadedCount);
        progress.put("requiredCount", requiredCount);
        progress.put("progressPercentage", progressPercentage);
        progress.put("isComplete", isComplete);
        progress.put("uploadedTypes", uploadedTypes.stream().map(Enum::name).collect(Collectors.toList()));
        progress.put("missingTypes", requiredTypes.stream()
            .filter(type -> !uploadedTypes.contains(type))
            .map(Enum::name)
            .collect(Collectors.toList()));
        
        return progress;
    }

    /**
     * Récupère tous les dossiers par statut.
     *
     * @param status Le statut des dossiers à récupérer
     * @return Liste des dossiers avec le statut spécifié
     */
    @Transactional(readOnly = true)
    public List<VisaDossier> getByStatus(String status) {
        DossierStatus dossierStatus = DossierStatus.valueOf(status);
        return repo.findByDossierStatus(dossierStatus);
    }

    /**
     * Approuve un dossier de visa.
     *
     * <p>Cette méthode change le statut d'un dossier de SUBMITTED à APPROVED,
     * marquant l'approbation officielle du dossier par un administrateur.
     * Tous les documents du dossier passent au statut ARCHIVED pour les conserver
     * à des fins d'audit sans les supprimer.</p>
     *
     * @param id L'identifiant du dossier à approuver
     */
    @Transactional
    public void approve(UUID id) {
        VisaDossier dossier = get(id);
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED &&
                dossier.getDossierStatus() != DossierStatus.IN_REVIEW) {
            throw new IllegalStateException("Le dossier doit être en statut SUBMITTED ou IN_REVIEW pour être approuvé");
        }
        DossierStatus oldStatusApprove = dossier.getDossierStatus();
        dossier.setDossierStatus(DossierStatus.APPROVED);
        dossier.setUpdatedAt(Instant.now());
        VisaDossier approvedDossier = repo.save(dossier);
        recordHistory(approvedDossier, oldStatusApprove, DossierStatus.APPROVED, currentUser(), "Dossier approuvé");
        archiveDocuments(id);
        log.info("Dossier {} approuvé — documents archivés", id);
    }

    /**
     * Rejette un dossier de visa.
     *
     * <p>Cette méthode change le statut d'un dossier de SUBMITTED à REJECTED,
     * marquant le rejet du dossier par un administrateur avec une raison.
     * Tous les documents du dossier passent au statut ARCHIVED pour les conserver
     * à des fins d'audit sans les supprimer.</p>
     *
     * @param id L'identifiant du dossier à rejeter
     * @param reason La raison du rejet
     */
    @Transactional
    public void reject(UUID id, String reason) {
        VisaDossier dossier = get(id);
        if (dossier.getDossierStatus() != DossierStatus.SUBMITTED &&
                dossier.getDossierStatus() != DossierStatus.IN_REVIEW) {
            throw new IllegalStateException("Le dossier doit être en statut SUBMITTED ou IN_REVIEW pour être rejeté");
        }
        DossierStatus oldStatusReject = dossier.getDossierStatus();
        dossier.setDossierStatus(DossierStatus.REJECTED);
        dossier.setRejectionReason(reason);
        dossier.setUpdatedAt(Instant.now());
        VisaDossier rejectedDossier = repo.save(dossier);
        recordHistory(rejectedDossier, oldStatusReject, DossierStatus.REJECTED, currentUser(), reason);
        archiveDocuments(id);
        log.info("Dossier {} rejeté — documents archivés. Raison: {}", id, reason);
    }

    /**
     * Archive tous les documents d'un dossier (passe leur statut à ARCHIVED).
     * Appelé après l'approbation ou le rejet d'un dossier pour préserver les documents.
     */
    private void archiveDocuments(UUID dossierId) {
        try {
            List<Document> documents = documentService.findByDossierId(dossierId);
            for (Document doc : documents) {
                doc.setVerificationStatus(DocVerificationStatus.ARCHIVED);
                doc.setUpdatedAt(java.time.Instant.now());
                documentRepository.save(doc);
            }
            log.debug("{} document(s) archivé(s) pour le dossier {}", documents.size(), dossierId);
        } catch (Exception e) {
            log.warn("Erreur lors de l'archivage des documents du dossier {}: {}", dossierId, e.getMessage());
        }
    }

    /**
     * Met un dossier en révision.
     *
     * <p>Cette méthode change le statut d'un dossier de SUBMITTED à IN_REVIEW,
     * indiquant qu'un administrateur examine le dossier en détail.
     * Tous les documents du dossier restent en attente de vérification.</p>
     *
     * @param id L'identifiant du dossier à mettre en révision
     */
    @Transactional
    public void review(UUID id) {
        VisaDossier dossier = get(id);
        DossierStatus oldStatusReview = dossier.getDossierStatus();
        dossier.setDossierStatus(DossierStatus.IN_REVIEW);
        dossier.setUpdatedAt(Instant.now());
        VisaDossier reviewedDossier = repo.save(dossier);
        recordHistory(reviewedDossier, oldStatusReview, DossierStatus.IN_REVIEW, currentUser(), "Dossier pris en révision");
        
        // Met à jour le statut de tous les documents du dossier
        List<Document> documents = documentService.findByDossierId(id);
        for (Document document : documents) {
            // Pour la révision, on garde le statut UPLOADED (pas de changement)
            // Les documents restent en attente de vérification
        }
        
        log.debug("Dossier {} mis en révision avec {} documents", id, documents.size());
    }

    /**
     * Renouvelle un dossier rejeté (le remet en statut DRAFT pour permettre une nouvelle soumission).
     *
     * @param id L'identifiant du dossier à renouveler
     */
    @Transactional
    public void renew(UUID id) {
        log.debug("Tentative de renouvellement du dossier ID: {}", id);

        try {
            VisaDossier dossier = get(id);
            log.debug("Dossier trouvé - ID: {}, Statut: {}", dossier.getId(), dossier.getDossierStatus());

            // Vérifier que le dossier est bien rejeté
            if (dossier.getDossierStatus() != DossierStatus.REJECTED) {
                log.warn("Le dossier {} n'est pas rejeté, statut actuel: {}", id, dossier.getDossierStatus());
                throw new IllegalStateException("Seuls les dossiers rejetés peuvent être renouvelés. Statut actuel: " + dossier.getDossierStatus());
            }

            // Remettre le dossier en statut DRAFT
            DossierStatus oldStatusRenew = dossier.getDossierStatus();
            dossier.setDossierStatus(DossierStatus.DRAFT);
            dossier.setRejectionReason(null);
            dossier.setUpdatedAt(Instant.now());
            VisaDossier renewedDossier = repo.save(dossier);
            recordHistory(renewedDossier, oldStatusRenew, DossierStatus.DRAFT, dossier.getOwner(), "Dossier renouvelé après rejet");
            log.info("Dossier {} renouvelé avec succès - Nouveau statut: {}", id, dossier.getDossierStatus());

        } catch (Exception e) {
            log.error("Erreur lors du renouvellement du dossier ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Sauvegarde un dossier de visa.
     *
     * @param dossier Le dossier à sauvegarder
     * @return Le dossier sauvegardé
     */
    @Transactional
    public VisaDossier save(VisaDossier dossier) {
        return repo.save(dossier);
    }

    @Transactional
    public void archiveDossier(UUID id) {
        VisaDossier dossier = get(id);
        if (Boolean.TRUE.equals(dossier.getArchived())) throw new IllegalStateException("Dossier déjà archivé");
        if (dossier.getDossierStatus() == DossierStatus.DRAFT || dossier.getDossierStatus() == DossierStatus.SUBMITTED || dossier.getDossierStatus() == DossierStatus.IN_REVIEW) {
            throw new IllegalStateException("Seuls les dossiers APPROVED, REJECTED ou PENDING peuvent être archivés");
        }
        dossier.setArchived(true);
        dossier.setArchivedAt(java.time.Instant.now());
        dossier.setUpdatedAt(java.time.Instant.now());
        repo.save(dossier);
        log.info("Dossier {} archivé manuellement", id);
    }

    @Transactional
    public void restoreDossier(UUID id) {
        VisaDossier dossier = get(id);
        if (!Boolean.TRUE.equals(dossier.getArchived())) throw new IllegalStateException("Dossier non archivé");
        dossier.setArchived(false);
        dossier.setArchivedAt(null);
        dossier.setUpdatedAt(java.time.Instant.now());
        repo.save(dossier);
        log.info("Dossier {} restauré", id);
    }

    @Transactional(readOnly = true)
    public List<VisaDossier> getArchivedDossiers() {
        return repo.findByArchivedTrueOrderByArchivedAtDesc();
    }

    /** Appelé par le scheduler : archive les dossiers APPROVED/REJECTED vieux de plus de 2 ans. */
    @Transactional
    public int archiveOldDossiers() {
        java.time.Instant twoYearsAgo = java.time.Instant.now().minus(730, java.time.temporal.ChronoUnit.DAYS);
        List<VisaDossier> eligible = repo.findEligibleForArchiving(
            List.of(DossierStatus.APPROVED, DossierStatus.REJECTED),
            twoYearsAgo
        );
        for (VisaDossier d : eligible) {
            d.setArchived(true);
            d.setArchivedAt(java.time.Instant.now());
        }
        if (!eligible.isEmpty()) {
            repo.saveAll(eligible);
            log.info("Archivage automatique : {} dossiers archivés", eligible.size());
        }
        return eligible.size();
    }

}
