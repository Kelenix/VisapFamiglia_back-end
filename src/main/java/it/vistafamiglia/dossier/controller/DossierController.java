package it.vistafamiglia.dossier.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.dossier.dto.ContactAgentRequest;
import it.vistafamiglia.dossier.dto.ContactAgentResponse;
import it.vistafamiglia.dossier.dto.CreateDossierRequest;
import it.vistafamiglia.dossier.dto.DossierHistoryEntryDto;
import it.vistafamiglia.dossier.dto.DossierResponse;
import it.vistafamiglia.dossier.entity.ContactRequest;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.mapper.DossierMapper;
import it.vistafamiglia.dossier.repository.ContactRequestRepository;
import it.vistafamiglia.dossier.repository.DossierStatusHistoryRepository;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.configuration.MessageService;
import it.vistafamiglia.securite.policy.PolicyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Contrôleur REST pour la gestion des dossiers de visa dans le système VisApp Famiglia.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux utilisateurs de gérer
 * leurs dossiers de visa : création, consultation et soumission. Il implémente
 * des contrôles de sécurité appropriés et respecte le workflow métier des
 * demandes de visa.</p>
 *
 * <p>Les fonctionnalités principales incluent :
 * <ul>
 *   <li><strong>Création de dossiers :</strong> Initialisation avec pays de destination</li>
 *   <li><strong>Consultation :</strong> Récupération des détails d'un dossier</li>
 *   <li><strong>Soumission :</strong> Envoi du dossier pour traitement</li>
 *   <li><strong>Sécurité :</strong> Contrôles d'authentification et d'autorisation</li>
 * </ul></p>
 *
 * <p>Le contrôleur utilise des annotations de sécurité Spring Security pour
 * garantir que seuls les utilisateurs authentifiés peuvent accéder aux
 * fonctionnalités appropriées. Il respecte également les bonnes pratiques
 * REST et inclut une documentation OpenAPI complète.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see DossierService
 * @see DossierMapper
 * @see CreateDossierRequest
 * @see DossierResponse
 */
@RestController
@RequestMapping("/api/v1/dossiers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Visa Dossier", description = "Endpoints pour la gestion des dossiers de visa")
public class DossierController {

    private final DossierService dossierService;
    private final DossierMapper dossierMapper;
    private final MessageService messageService;
    private final PolicyService policyService;
    private final DossierStatusHistoryRepository historyRepository;
    private final ContactRequestRepository contactRequestRepository;

    /**
     * Vérifie que l'utilisateur est le propriétaire du dossier.
     * @param dossier Le dossier à vérifier
     * @param user L'utilisateur connecté
     * @return true si l'utilisateur est le propriétaire, false sinon
     */
    /** Vérifie que l'utilisateur est le propriétaire, un agent/admin, ou un parent vérifié */
    private boolean canAccess(VisaDossier dossier, User user) {
        // Admin et Agent : accès total
        if (user.getRoles().contains(RoleName.ROLE_ADMIN) ||
            user.getRoles().contains(RoleName.ROLE_AGENT)) {
            return true;
        }
        // Propriétaire (étudiant)
        if (dossier.getOwner() != null && dossier.getOwner().getId().equals(user.getId())) {
            return true;
        }
        // Parent avec lien vérifié : déléguer à PolicyService
        if (user.getRoles().contains(RoleName.ROLE_PARENT)) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            return policyService.canAccessDossier(auth, dossier.getId());
        }
        return false;
    }

    // Alias pour la compatibilité avec le code existant
    private boolean isOwner(VisaDossier dossier, User user) {
        return canAccess(dossier, user);
    }

    /**
     * Crée un nouveau dossier de visa pour l'utilisateur connecté.
     *
     * <p>Cet endpoint permet aux utilisateurs de créer un nouveau dossier
     * de visa en spécifiant le pays de destination. Le dossier est créé
     * en statut DRAFT, permettant à l'utilisateur de le compléter
     * progressivement avant soumission.</p>
     *
     * <p>Le processus de création inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification des données de la requête</li>
     *   <li><strong>Création :</strong> Initialisation du dossier avec statut DRAFT</li>
     *   <li><strong>Association :</strong> Liaison avec l'utilisateur connecté</li>
     *   <li><strong>Persistance :</strong> Sauvegarde en base de données</li>
     *   <li><strong>Réponse :</strong> Retour des informations du dossier créé</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>L'utilisateur doit être authentifié</li>
     *   <li>Le pays de destination est obligatoire</li>
     *   <li>Le statut initial est toujours DRAFT</li>
     *   <li>L'utilisateur devient automatiquement le propriétaire</li>
     * </ul></p>
     *
     * @param user L'utilisateur authentifié qui crée le dossier
     * @param request Les données de création du dossier (pays de destination)
     * @return ResponseEntity contenant les informations du dossier créé
     */
    @PostMapping
    @Operation(summary = "Créer un dossier de visa", description = "Crée un nouveau dossier de visa pour l'utilisateur connecté")
    public ResponseEntity<DossierResponse> create(@AuthenticationPrincipal User user, @RequestBody CreateDossierRequest request) {
        //String dossiernumber = UUID.randomUUID().toString();
        String dossierNumber = UUID.randomUUID().toString();
        VisaDossier dossier = dossierService.create(user, request.getVisaCountry(), dossierNumber);
        return ResponseEntity.ok(dossierMapper.toResponse(dossier));
    }

    /**
     * Récupère les détails d'un dossier de visa par son identifiant.
     *
     * <p>Cet endpoint permet aux utilisateurs de consulter les détails
     * d'un dossier de visa spécifique. L'accès est contrôlé par
     * l'authentification, garantissant que seuls les utilisateurs
     * connectés peuvent accéder aux informations des dossiers.</p>
     *
     * <p>Le processus de récupération inclut :
     * <ul>
     *   <li><strong>Authentification :</strong> Vérification de l'utilisateur connecté</li>
     *   <li><strong>Recherche :</strong> Récupération du dossier par ID</li>
     *   <li><strong>Validation :</strong> Vérification de l'existence du dossier</li>
     *   <li><strong>Transformation :</strong> Conversion en DTO pour la réponse</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>L'utilisateur doit être authentifié ({@code isAuthenticated()})</li>
     *   <li>L'accès est contrôlé au niveau de l'application</li>
     *   <li>Les informations sensibles sont filtrées par le mapper</li>
     * </ul></p>
     *
     * <p><strong>Note :</strong> Cette implémentation actuelle ne vérifie
     * pas que l'utilisateur est le propriétaire du dossier. Pour une
     * sécurité renforcée, il serait recommandé d'ajouter une vérification
     * de propriété ou d'utiliser des contrôles d'accès plus granulaires.</p>
     *
     * @param id L'identifiant unique du dossier à récupérer
     * @return ResponseEntity contenant les détails du dossier
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Récupérer un dossier de visa", description = "Récupère les détails d'un dossier de visa par son ID")
    public ResponseEntity<DossierResponse> get(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        VisaDossier visaDossier = dossierService.get(id);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du dossier
        if (!isOwner(visaDossier, user)) {
            return ResponseEntity.status(403).build();
        }
        
        DossierResponse response = dossierMapper.toResponse(visaDossier);
        
        // Ajouter les informations de complétude
        boolean isComplete = dossierService.isDossierComplete(visaDossier);
        List<String> missingDocuments = dossierService.getMissingDocuments(id);
        
        DossierResponse enhancedResponse = new DossierResponse(
            response.id(),
            response.dossierNumber(),
            response.visaCountry(),
            response.status(),
            response.createdAt(),
            response.submittedAt(),
            response.rejectionReason(),
            response.owner(),
            isComplete,
            missingDocuments.size(),
            missingDocuments
        );
        
        return ResponseEntity.ok(enhancedResponse);
    }

    /**
     * Soumet un dossier de visa pour traitement.
     *
     * <p>Cet endpoint permet aux utilisateurs de soumettre officiellement
     * leur dossier de visa pour traitement par les agents VisApp. Une fois
     * soumis, le dossier passe au statut SUBMITTED et ne peut plus être modifié.</p>
     *
     * <p>Le processus de soumission inclut :
     * <ul>
     *   <li><strong>Récupération :</strong> Obtention du dossier par ID</li>
     *   <li><strong>Validation :</strong> Vérification que le dossier peut être soumis</li>
     *   <li><strong>Transition :</strong> Changement de statut de DRAFT à SUBMITTED</li>
     *   <li><strong>Timestamp :</strong> Enregistrement de la date de soumission</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seuls les dossiers en statut DRAFT peuvent être soumis</li>
     *   <li>La soumission est irréversible</li>
     *   <li>Le dossier est verrouillé pour modification</li>
     *   <li>Le processus de traitement commence automatiquement</li>
     * </ul></p>
     *
     * <p><strong>Implications après soumission :</strong>
     * <ul>
     *   <li>Le dossier devient accessible aux agents VisApp</li>
     *   <li>Des notifications sont envoyées aux parties concernées</li>
     *   <li>Le workflow de traitement s'active</li>
     *   <li>L'utilisateur ne peut plus modifier le dossier</li>
     * </ul></p>
     *
     * @param id L'identifiant du dossier à soumettre
     * @return ResponseEntity vide avec code 204 (No Content) en cas de succès
     */
    @PostMapping("/{id}/submit")
    @Operation(summary = "Soumettre un dossier de visa", description = "Soumet un dossier de visa pour traitement")
    public ResponseEntity<Map<String, Object>> submit(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        VisaDossier visaDossier = dossierService.get(id);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du dossier
        if (!isOwner(visaDossier, user)) {
            return ResponseEntity.status(403).build();
        }
        dossierService.submit(visaDossier);

        // Récupérer le dossier à jour après la soumission
        visaDossier = dossierService.get(id);

        // Vérifier si le dossier est complet
        boolean isComplete = dossierService.isDossierComplete(visaDossier);
        List<String> missingDocuments = dossierService.getMissingDocuments(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", messageService.getDossierSubmissionMessage(user, visaDossier.getDossierNumber(), isComplete));
        response.put("status", "SUBMITTED");
        response.put("dossierId", id.toString());
        response.put("isComplete", isComplete);
        response.put("missingDocuments", missingDocuments);
        response.put("missingDocumentsCount", missingDocuments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Liste tous les dossiers de visa de l'utilisateur connecté.
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister mes dossiers", description = "Retourne tous les dossiers de visa de l'utilisateur connecté")
    public ResponseEntity<List<DossierResponse>> listAll(@AuthenticationPrincipal User user) {
        List<VisaDossier> dossiers = dossierService.getByOwner(user);
        List<DossierResponse> responses = dossiers.stream()
                .map(dossier -> {
                    DossierResponse response = dossierMapper.toResponse(dossier);
                    boolean isComplete = dossierService.isDossierComplete(dossier);
                    List<String> missingDocuments = dossierService.getMissingDocuments(dossier.getId());
                    
                    return new DossierResponse(
                        response.id(),
                        response.dossierNumber(),
                        response.visaCountry(),
                        response.status(),
                        response.createdAt(),
                        response.submittedAt(),
                        response.rejectionReason(),
                        response.owner(),
                        isComplete,
                        missingDocuments.size(),
                        missingDocuments
                    );
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Met à jour un dossier (visaCountry).
     */
    @PatchMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mettre à jour un dossier", description = "Met à jour les informations d'un dossier (visaCountry)")
    public ResponseEntity<DossierResponse> update(@PathVariable UUID id, @RequestBody Map<String, String> body, @AuthenticationPrincipal User user) {
        VisaDossier dossier = dossierService.get(id);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du dossier
        if (!isOwner(dossier, user)) {
            return ResponseEntity.status(403).build();
        }
        
        String visaCountry = body != null ? body.get("visaCountry") : null;
        VisaDossier updated = dossierService.update(id, visaCountry);
        return ResponseEntity.ok(dossierMapper.toResponse(updated));
    }


    /**
     * Récupère tous les dossiers par statut (pour les administrateurs).
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les dossiers par statut", description = "Retourne tous les dossiers avec un statut spécifique")
    public ResponseEntity<List<DossierResponse>> getByStatus(@PathVariable String status) {
        List<VisaDossier> dossiers = dossierService.getByStatus(status);
        List<DossierResponse> response = dossiers.stream().map(dossierMapper::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les informations de progression d'un dossier.
     */
    @GetMapping("/{id}/progress")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Récupérer la progression d'un dossier", description = "Retourne les informations de progression des documents d'un dossier")
    public ResponseEntity<Map<String, Object>> getProgress(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        VisaDossier dossier = dossierService.get(id);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du dossier
        if (!isOwner(dossier, user)) {
            return ResponseEntity.status(403).build();
        }
        
        Map<String, Object> progress = dossierService.getDossierProgress(id);
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/{id}/missing-documents")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Récupérer les documents manquants", description = "Retourne la liste des types de documents manquants pour un dossier")
    public ResponseEntity<List<String>> getMissingDocuments(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        VisaDossier dossier = dossierService.get(id);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du dossier
        if (!isOwner(dossier, user)) {
            return ResponseEntity.status(403).build();
        }
        
        List<String> missingDocuments = dossierService.getMissingDocuments(id);
        return ResponseEntity.ok(missingDocuments);
    }

    @PostMapping("/{id}/contact-agent")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Contacter un agent Visa", description = "Crée et persiste une demande de contact avec un agent Visa pour un dossier spécifique")
    public ResponseEntity<ContactAgentResponse> contactAgent(
            @PathVariable UUID id,
            @RequestBody @Valid ContactAgentRequest request,
            @AuthenticationPrincipal User currentUser) {

        // Vérifier que le dossier existe
        VisaDossier dossier = dossierService.get(id);

        // Persister la demande de contact
        ContactRequest saved = contactRequestRepository.save(
            ContactRequest.builder()
                .dossier(dossier)
                .requester(currentUser)
                .subject(request.getSubject())
                .message(request.getMessage())
                .preferredContactType(request.getPreferredContactType().name())
                .build()
        );

        ContactAgentResponse response = new ContactAgentResponse(
            saved.getId().toString(),
            "Votre demande de contact a été enregistrée. Un agent Visa vous contactera dans les plus brefs délais.",
            "PENDING",
            request.getPreferredContactType().name(),
            saved.getCreatedAt(),
            24, // 24 heures de délai estimé
            null // Pas d'agent assigné immédiatement
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Approuve un dossier de visa (pour les administrateurs).
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AGENT')")
    @Operation(summary = "Approuver un dossier", description = "Approuve un dossier de visa soumis (Admin/Agent uniquement)")
    public ResponseEntity<Map<String, String>> approve(@PathVariable UUID id) {
        try {
            VisaDossier dossier = dossierService.get(id);
            dossierService.approve(id);

            Map<String, String> response = new HashMap<>();
            response.put("message", messageService.getDossierApprovalMessage(dossier.getDossierNumber()));
            response.put("status", "APPROVED");
            response.put("dossierId", id.toString());

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            log.warn("Approbation refusée pour le dossier {}: {}", id, e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            log.error("Erreur lors de l'approbation du dossier {}: {}", id, e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Erreur lors de l'approbation: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Rejette un dossier de visa (pour les administrateurs).
     */
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AGENT')")
    @Operation(summary = "Rejeter un dossier", description = "Rejette un dossier de visa avec une raison (Admin/Agent uniquement)")
    public ResponseEntity<Map<String, String>> reject(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        try {
            VisaDossier dossier = dossierService.get(id);
            String reason = body != null ? body.get("reason") : "Raison non spécifiée";
            dossierService.reject(id, reason);

            Map<String, String> response = new HashMap<>();
            response.put("message", messageService.getDossierRejectionMessage(dossier.getDossierNumber(), reason));
            response.put("status", "REJECTED");
            response.put("dossierId", id.toString());
            response.put("reason", reason);

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            log.warn("Rejet refusé pour le dossier {}: {}", id, e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            log.error("Erreur lors du rejet du dossier {}: {}", id, e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Erreur lors du rejet: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Met un dossier en révision (pour les administrateurs).
     */
    @PostMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AGENT')")
    @Operation(summary = "Mettre en révision un dossier", description = "Met un dossier en révision pour examen détaillé (Admin/Agent uniquement)")
    public ResponseEntity<Map<String, String>> review(@PathVariable UUID id) {
        try {
            VisaDossier dossier = dossierService.get(id);
            dossierService.review(id);

            Map<String, String> response = new HashMap<>();
            response.put("message", messageService.getDossierReviewMessage(dossier.getDossierNumber()));
            response.put("status", "IN_REVIEW");
            response.put("dossierId", id.toString());

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            log.warn("Mise en révision refusée pour le dossier {}: {}", id, e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            log.error("Erreur lors de la mise en révision du dossier {}: {}", id, e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Erreur lors de la mise en révision: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Renouvelle un dossier rejeté (le remet en statut DRAFT pour permettre une nouvelle soumission).
     */
    @PostMapping("/{id}/renew")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Renouveler un dossier", description = "Renouvelle un dossier rejeté en le remettant en statut DRAFT")
    public ResponseEntity<Map<String, String>> renew(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        VisaDossier dossier = dossierService.get(id);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du dossier
        if (!isOwner(dossier, user)) {
            return ResponseEntity.status(403).build();
        }
        
        try {
            log.debug("Contrôleur - Renouvellement du dossier ID: {}", id);
            dossierService.renew(id);

            Map<String, String> response = new HashMap<>();
            response.put("message", messageService.getDossierRenewalMessage(user, dossier.getDossierNumber()));
            response.put("status", "RENEWED");
            response.put("dossierId", id.toString());

            log.debug("Contrôleur - Renouvellement réussi");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Contrôleur - Erreur lors du renouvellement: {}", e.getMessage(), e);
            
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Erreur lors du renouvellement du dossier");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("dossierId", id.toString());
            
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Supprime un dossier (pour les administrateurs).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Supprimer un dossier", description = "Supprime un dossier et tous ses documents associés")
    public ResponseEntity<Map<String, String>> delete(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        VisaDossier dossier = dossierService.get(id);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du dossier
        if (!isOwner(dossier, user)) {
            return ResponseEntity.status(403).build();
        }
        
        dossierService.delete(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", messageService.getDossierDeletionMessage(user, dossier.getDossierNumber()));
        response.put("status", "DELETED");
        response.put("dossierId", id.toString());

        return ResponseEntity.ok(response);
    }

    /**
     * Retourne l'historique chronologique des changements de statut d'un dossier.
     * Accessible par : l'étudiant propriétaire, les agents, les admins.
     */
    @GetMapping("/{id}/history")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Historique des statuts", description = "Retourne la timeline des changements de statut du dossier")
    public ResponseEntity<List<DossierHistoryEntryDto>> getHistory(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {

        VisaDossier dossier = dossierService.get(id);

        // Vérification accès : propriétaire, agent ou admin
        boolean isOwner = dossier.getOwner() != null
                && dossier.getOwner().getId().equals(currentUser.getId());
        boolean isPrivileged = currentUser.getRoles().stream()
                .anyMatch(r -> r == RoleName.ROLE_ADMIN || r == RoleName.ROLE_AGENT);

        if (!isOwner && !isPrivileged) {
            return ResponseEntity.status(403).build();
        }

        List<DossierHistoryEntryDto> history = historyRepository
                .findByDossierIdOrderByChangedAtAsc(id)
                .stream()
                .map(DossierHistoryEntryDto::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(history);
    }

}
