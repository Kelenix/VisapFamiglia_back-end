package it.vistafamiglia.dossier.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.dossier.dto.CreateDossierRequest;
import it.vistafamiglia.dossier.dto.DossierResponse;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.mapper.DossierMapper;
import it.vistafamiglia.dossier.service.DossierService;
import it.vistafamiglia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
@RequestMapping("/api/dossiers")
@RequiredArgsConstructor
@Tag(name = "Visa Dossier", description = "Endpoints pour la gestion des dossiers de visa")
public class DossierController {

    /** Service de gestion des dossiers de visa */
    private final DossierService dossierService;

    /** Mapper pour convertir entre entités VisaDossier et DTOs DossierResponse */
    private final DossierMapper dossierMapper;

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
    public ResponseEntity<DossierResponse> get(@PathVariable Long id) {
        VisaDossier visaDossier = dossierService.get(id);
        return ResponseEntity.ok(dossierMapper.toResponse(visaDossier));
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
    public ResponseEntity<Map<String, String>> submit(@PathVariable Long id) {
        VisaDossier visaDossier = dossierService.get(id);
        dossierService.submit(visaDossier);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Dossier soumis avec succès");
        response.put("status", "SUBMITTED");
        response.put("dossierId", id.toString());

        return ResponseEntity.ok(response);
    }

    /**
     * Liste tous les dossiers de visa.
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister tous les dossiers", description = "Retourne tous les dossiers de visa")
    public ResponseEntity<List<DossierResponse>> listAll() {
        List<VisaDossier> dossiers = dossierService.getAll();
        List<DossierResponse> response = dossiers.stream().map(dossierMapper::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Met à jour un dossier (visaCountry).
     */
    @PatchMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mettre à jour un dossier", description = "Met à jour les informations d'un dossier (visaCountry)")
    public ResponseEntity<DossierResponse> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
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
    public ResponseEntity<Map<String, Object>> getProgress(@PathVariable Long id) {
        Map<String, Object> progress = dossierService.getDossierProgress(id);
        return ResponseEntity.ok(progress);
    }

    /**
     * Approuve un dossier de visa (pour les administrateurs).
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Approuver un dossier", description = "Approuve un dossier de visa soumis")
    public ResponseEntity<Map<String, String>> approve(@PathVariable Long id) {
        dossierService.approve(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Dossier approuvé avec succès");
        response.put("status", "APPROVED");
        response.put("dossierId", id.toString());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Rejette un dossier de visa (pour les administrateurs).
     */
    @PostMapping("/{id}/reject")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Rejeter un dossier", description = "Rejette un dossier de visa avec une raison")
    public ResponseEntity<Map<String, String>> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body != null ? body.get("reason") : "Raison non spécifiée";
        dossierService.reject(id, reason);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Dossier rejeté avec succès");
        response.put("status", "REJECTED");
        response.put("dossierId", id.toString());
        response.put("reason", reason);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Met un dossier en révision (pour les administrateurs).
     */
    @PostMapping("/{id}/review")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mettre en révision un dossier", description = "Met un dossier en révision pour examen détaillé")
    public ResponseEntity<Map<String, String>> review(@PathVariable Long id) {
        dossierService.review(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Dossier mis en révision avec succès");
        response.put("status", "IN_REVIEW");
        response.put("dossierId", id.toString());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Supprime un dossier (pour les administrateurs).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Supprimer un dossier", description = "Supprime un dossier et tous ses documents associés")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        dossierService.delete(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Dossier supprimé avec succès");
        response.put("status", "DELETED");
        response.put("dossierId", id.toString());
        
        return ResponseEntity.ok(response);
    }

}
