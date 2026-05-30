package it.vistafamiglia.document.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.document.dto.DocumentResponse;
import it.vistafamiglia.document.dto.VerifyDocumentRequest;
import it.vistafamiglia.document.entity.Document;
import it.vistafamiglia.document.entity.DocumentType;
import it.vistafamiglia.document.mapper.DocumentMapper;
import it.vistafamiglia.document.service.DocumentService;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.configuration.MessageService;
import it.vistafamiglia.securite.policy.PolicyService;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des documents dans le système VisApp Famiglia.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux utilisateurs et administrateurs
 * de gérer les documents de visa : upload, téléchargement, vérification et gestion
 * des métadonnées. Il implémente des contrôles de sécurité avancés et une gestion
 * fine des permissions d'accès.</p>
 *
 * <p>Les fonctionnalités principales incluent :
 * <ul>
 *   <li><strong>Upload de documents :</strong> Support multipart avec validation des types et tailles</li>
 *   <li><strong>Téléchargement sécurisé :</strong> Contrôle d'accès basé sur les rôles et la propriété</li>
 *   <li><strong>Vérification administrative :</strong> Workflow de validation des documents</li>
 *   <li><strong>Sécurité :</strong> Contrôles ABAC (Attribute-Based Access Control) avancés</li>
 * </ul></p>
 *
 * <p>Le contrôleur utilise des annotations de sécurité Spring Security et des
 * contrôles d'accès personnalisés pour garantir que seuls les utilisateurs
 * autorisés peuvent accéder aux documents appropriés.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see DocumentService
 * @see DossierService
 * @see DocumentMapper
 */
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Document Management", description = "Endpoints pour la gestion des documents de visa")
public class DocumentController {

    /** Service de gestion des documents */
    private final DocumentService documentService;

    /** Service de gestion des dossiers de visa */
    private final DossierService dossierService;

    /** Mapper pour convertir entre entités Document et DTOs DocumentResponse */
    private final DocumentMapper documentMapper;

    /** Service de gestion des messages personnalisés */
    private final MessageService messageService;

    /** Service des politiques d'accès (parent, agent, admin) */
    private final PolicyService policyService;

    /**
     * Upload d'un document pour un dossier de visa spécifique.
     *
     * <p>Cet endpoint permet aux utilisateurs d'uploader des documents
     * dans le cadre de leurs dossiers de visa. Il supporte les formats
     * multipart et inclut des validations de sécurité avancées.</p>
     *
     * <p>Le processus d'upload inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Type de document et format de fichier</li>
     *   <li><strong>Sécurité :</strong> Génération de hash SHA-256 et stockage sécurisé</li>
     *   <li><strong>Organisation :</strong> Stockage hiérarchique par dossier</li>
     *   <li><strong>Métadonnées :</strong> Création automatique des informations de document</li>
     * </ul></p>
     *
     * <p><strong>Types de fichiers acceptés :</strong>
     * <ul>
     *   <li>application/pdf - Documents PDF</li>
     *   <li>image/jpeg - Images JPEG</li>
     *   <li>image/png - Images PNG</li>
     * </ul></p>
     *
     * <p><strong>Limitations :</strong>
     * <ul>
     *   <li>Taille maximale : 1 MB par fichier</li>
     *   <li>Types de documents : Selon la classification métier</li>
     *   <li>Authentification : Utilisateur connecté requis</li>
     * </ul></p>
     *
     * @param dossierId Identifiant du dossier de visa associé
     * @param type Type de document selon la classification métier
     * @param file Fichier multipart à uploader
     * @param user Utilisateur authentifié qui effectue l'upload
     * @return ResponseEntity contenant les informations du document uploadé
     * @throws IOException en cas d'erreur lors de l'écriture du fichier
     */
    @PostMapping(path = "/{dossierId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Télécharger un document", description = "Télécharge un document pour un dossier de visa spécifique. Seul le propriétaire du dossier (ou admin/agent) peut uploader.")
    public ResponseEntity<DocumentResponse> upload(@PathVariable UUID dossierId,
                                                    @RequestParam("type") DocumentType type,
                                                    @RequestParam("file") MultipartFile file,
                                                    @AuthenticationPrincipal User user) throws IOException {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        var dossier = dossierService.get(dossierId);

        // Vérification d'ownership : propriétaire du dossier OU admin/agent
        boolean isOwner = dossier.getOwner() != null && dossier.getOwner().getId().equals(user.getId());
        boolean isPrivileged = user.getRoles() != null && user.getRoles().stream().anyMatch(role ->
                role == RoleName.ROLE_ADMIN || role == RoleName.ROLE_AGENT);

        if (!isOwner && !isPrivileged) {
            log.warn("Upload refusé : utilisateur {} n'est pas propriétaire du dossier {} et n'a pas de rôle privilégié",
                    user.getId(), dossierId);
            return ResponseEntity.status(403).build();
        }

        Document document = documentService.store(dossier, type, file, user);
        return ResponseEntity.ok(documentMapper.toResponse(document));
    }

    /**
     * Vérification d'un document par un administrateur ou agent.
     *
     * <p>Cet endpoint permet aux administrateurs et agents VisApp de vérifier
     * ou rejeter les documents soumis par les utilisateurs. Il implémente
     * un workflow de validation avec contrôles de sécurité appropriés.</p>
     *
     * <p>Le processus de vérification inclut :
     * <ul>
     *   <li><strong>Autorisation :</strong> Vérification des permissions via @PreAuthorize</li>
     *   <li><strong>Validation :</strong> Contrôle des statuts de vérification autorisés</li>
     *   <li><strong>Mise à jour :</strong> Modification du statut et de la date de vérification</li>
     *   <li><strong>Audit :</strong> Traçabilité des actions de vérification</li>
     * </ul></p>
     *
     * <p><strong>Statuts de vérification autorisés :</strong>
     * <ul>
     *   <li>VERIFIED - Document approuvé et validé</li>
     *   <li>REJECTED - Document rejeté avec raison optionnelle</li>
     * </ul></p>
     *
     * <p><strong>Sécurité :</strong> L'accès est contrôlé par la politique
     * {@code @policy.canVerifyDocument(authentication)} qui vérifie les
     * permissions de l'utilisateur pour la vérification de documents.</p>
     *
     * @param documentId Identifiant du document à vérifier
     * @param request Requête de vérification contenant le statut et la raison
     * @return ResponseEntity contenant le document mis à jour
     */
    @PreAuthorize("@policyService.canVerifyDocuments(authentication)")
    @PostMapping("/{documentId}/verify")
    @Operation(summary = "Vérifier un document", description = "Marque un document comme vérifié par un administrateur")
    public ResponseEntity<DocumentResponse> verify(@PathVariable UUID documentId, @RequestBody @Valid VerifyDocumentRequest request) {
        Document document = documentService.getById(documentId);
        document = documentService.verify(document, request.getStatus());
        return ResponseEntity.ok(documentMapper.toResponse(document));
    }

    /**
     * Téléchargement sécurisé d'un document depuis le serveur.
     *
     * <p>Cet endpoint permet aux utilisateurs de télécharger des documents
     * avec des contrôles d'accès avancés basés sur les attributs (ABAC).
     * L'accès est restreint selon des règles métier spécifiques.</p>
     *
     * <p>Les règles d'accès ABAC incluent :
     * <ul>
     *   <li><strong>Administrateurs :</strong> Accès complet à tous les documents</li>
     *   <li><strong>Propriétaires :</strong> Accès aux documents qu'ils ont uploadés</li>
     *   <li><strong>Propriétaires de dossier :</strong> Accès aux documents de leurs dossiers</li>
     * </ul></p>
     *
     * <p>Le processus de téléchargement inclut :
     * <ul>
     *   <li><strong>Vérification d'accès :</strong> Contrôle des permissions selon les règles ABAC</li>
     *   <li><strong>Récupération du fichier :</strong> Lecture depuis le système de stockage</li>
     *   <li><strong>En-têtes HTTP :</strong> Configuration appropriée pour le téléchargement</li>
     *   <li><strong>Type MIME :</strong> Définition du type de contenu pour l'affichage</li>
     * </ul></p>
     *
     * <p><strong>Sécurité :</strong> L'implémentation ABAC garantit que seuls
     * les utilisateurs autorisés peuvent accéder aux documents, même si
     * l'URL est connue. Les tentatives d'accès non autorisé retournent
     * un code d'erreur 403 (Forbidden).</p>
     *
     * @param documentId Identifiant du document à télécharger
     * @param user Utilisateur authentifié demandant le téléchargement
     * @return ResponseEntity contenant le fichier avec en-têtes appropriés
     * @throws IOException en cas d'erreur lors de la lecture du fichier
     */
    @GetMapping("/{documentId}/download")
    @Operation(summary = "Télécharger un document", description = "Télécharge un document depuis le serveur")
    public ResponseEntity<byte[]> download(@PathVariable UUID documentId,
                                           @AuthenticationPrincipal User user) throws IOException {
        Document document = documentService.getById(documentId);
        // ABAC: admin, agent, or uploader
        boolean allowed = false;
        if (user != null) {
            var roles = user.getRoles();
            allowed = (roles != null && (roles.contains(RoleName.ROLE_ADMIN) || roles.contains(RoleName.ROLE_AGENT)))
                    || (document.getUploadedBy() != null && user.getId().equals(document.getUploadedBy().getId()));
        }
        if (!allowed) {
            return ResponseEntity.status(403).build();
        }
        byte[] bytes = documentService.readFileBytes(document);
        String rawName = document.getOriginalFilename() != null
                ? document.getOriginalFilename()
                : documentId.toString();
        // Supprime les caractères interdits dans un nom de fichier HTTP (injection de header)
        String safeFilename = rawName.replaceAll("[\\r\\n\"\\\\]", "_").trim();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + safeFilename + "\"")
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .body(bytes);
    }

    /**
     * Liste tous les documents.
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister mes documents", description = "Retourne tous les documents de l'utilisateur connecté")
    public ResponseEntity<List<DocumentResponse>> listAll(@RequestParam(required = false) UUID dossierId, @AuthenticationPrincipal User user) {
        log.debug("listAll appelé avec dossierId: {}", dossierId);
        
        List<Document> documents;
        if (dossierId != null) {
            // Vérifier que l'utilisateur a accès au dossier
            VisaDossier dossier = dossierService.get(dossierId);
            
            // Vérifier l'accès : propriétaire, agent, admin OU parent avec lien vérifié
            boolean isOwner  = dossier.getOwner() != null && dossier.getOwner().getId().equals(user.getId());
            boolean isPrivileged = user.getRoles().stream().anyMatch(role ->
                                       role == RoleName.ROLE_ADMIN || role == RoleName.ROLE_AGENT);
            boolean isParentWithLink = user.getRoles().contains(RoleName.ROLE_PARENT) &&
                                       policyService.canAccessDossier(
                                           org.springframework.security.core.context.SecurityContextHolder
                                               .getContext().getAuthentication(), dossierId);

            if (!isOwner && !isPrivileged && !isParentWithLink) {
                log.warn("Accès refusé pour l'utilisateur {} au dossier {}", user.getId(), dossierId);
                return ResponseEntity.status(403).build();
            }
            
            // Récupérer les documents d'un dossier spécifique
            documents = documentService.findByDossierId(dossierId);
            log.debug("Documents trouvés pour le dossier {}: {}", dossierId, documents.size());
        } else {
            // Récupérer tous les documents de l'utilisateur connecté
            documents = documentService.findByUploadedBy(user);
            log.debug("Documents de l'utilisateur récupérés: {}", documents.size());
        }

        List<DocumentResponse> response = documents.stream().map(documentMapper::toResponse).toList();

        // Debug: Vérifier le statut de chaque document dans la réponse
        for (DocumentResponse doc : response) {
            log.debug("Document ID: {}, Status: {}, Type: {}", doc.id(), doc.verificationStatus(), doc.type());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Met à jour les méta-données d'un document (originalFilename, contentType).
     */
    @PatchMapping("/{documentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mettre à jour un document", description = "Met à jour originalFilename/contentType du document")
    public ResponseEntity<DocumentResponse> update(@PathVariable UUID documentId, @RequestBody java.util.Map<String, String> body, @AuthenticationPrincipal User user) {
        Document document = documentService.getById(documentId);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du document
        if (!document.getUploadedBy().getId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }
        
        String originalFilename = body != null ? body.get("originalFilename") : null;
        String contentType = body != null ? body.get("contentType") : null;
        Document updated = documentService.update(documentId, originalFilename, contentType);
        DocumentResponse response = documentMapper.toResponse(updated);
        
        // Ajouter un message personnalisé dans les headers
        String message = messageService.getDocumentUpdateMessage(user, document.getType().name());
        return ResponseEntity.ok()
                .header("X-Message", message)
                .body(response);
    }

    /**
     * Supprime un document et le fichier associé.
     */
    @DeleteMapping("/{documentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Supprimer un document", description = "Supprime un document et son fichier du stockage")
    public ResponseEntity<Void> delete(@PathVariable UUID documentId, @AuthenticationPrincipal User user) throws IOException {
        Document document = documentService.getById(documentId);
        
        // Vérification de sécurité : l'utilisateur doit être le propriétaire du document
        if (!document.getUploadedBy().getId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }
        
        documentService.delete(documentId);
        
        // Ajouter un message personnalisé dans les headers
        String message = messageService.getDocumentDeletionMessage(user, document.getType().name());
        return ResponseEntity.ok()
                .header("X-Message", message)
                .build();
    }
}
