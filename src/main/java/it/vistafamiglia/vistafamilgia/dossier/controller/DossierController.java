package it.vistafamiglia.vistafamilgia.dossier.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.vistafamilgia.dossier.dto.CreateDossierRequest;
import it.vistafamiglia.vistafamilgia.dossier.dto.DossierResponse;
import it.vistafamiglia.vistafamilgia.dossier.entity.VisaDossier;
import it.vistafamiglia.vistafamilgia.dossier.mapper.DossierMapper;
import it.vistafamiglia.vistafamilgia.dossier.service.DossierService;
import it.vistafamiglia.vistafamilgia.user.entity.User;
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
        VisaDossier dossier = dossierService.create(user, request.getVisaCountry());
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
    public ResponseEntity<DossierResponse> get(@PathVariable UUID id) {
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
    public ResponseEntity<Map<String, String>> submit(@PathVariable UUID id) {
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
    public ResponseEntity<DossierResponse> update(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        String visaCountry = body != null ? body.get("visaCountry") : null;
        VisaDossier updated = dossierService.update(id, visaCountry);
        return ResponseEntity.ok(dossierMapper.toResponse(updated));
    }

    /**
     * Supprime un dossier.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Supprimer un dossier", description = "Supprime un dossier de visa par ID")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        dossierService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
