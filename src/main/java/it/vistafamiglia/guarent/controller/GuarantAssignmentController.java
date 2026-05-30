package it.vistafamiglia.guarent.controller;

import it.vistafamiglia.guarent.dto.AssigmentGuarantRequest;
import it.vistafamiglia.guarent.dto.GuarantAssigmentDto;
import it.vistafamiglia.guarent.entity.AssignmentStatus;
import it.vistafamiglia.guarent.entity.GuarantAssignment;
import it.vistafamiglia.guarent.service.GuarantAssignmentService;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.user.dto.UserDto;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
import it.vistafamiglia.guarent.repository.GuarantAssignmentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Optional;

/**
 * Contrôleur REST pour la gestion des assignations de garant dans le système VisApp Famiglia.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux agents, administrateurs et garants
 * de gérer les assignations de garant : création d'assignations, mise à jour des statuts
 * et consultation des engagements. Il implémente des contrôles de sécurité appropriés
 * et respecte le workflow métier des engagements de garant.</p>
 *
 * <p>Les fonctionnalités principales incluent :
 * <ul>
 *   <li><strong>Assignation de garants :</strong> Création d'assignations par les agents</li>
 *   <li><strong>Gestion des statuts :</strong> Mise à jour des engagements par les garants</li>
 *   <li><strong>Consultation :</strong> Récupération des assignations existantes</li>
 *   <li><strong>Sécurité :</strong> Contrôles d'authentification et d'autorisation par rôle</li>
 * </ul></p>
 *
 * <p>Le contrôleur utilise des annotations de sécurité Spring Security pour
 * garantir que seuls les utilisateurs avec les rôles appropriés peuvent
 * accéder aux fonctionnalités correspondantes. Il respecte également les
 * bonnes pratiques REST et gère les assignations de garant de manière sécurisée.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see GuarantAssignmentService
 * @see AssigmentGuarantRequest
 * @see GuarantAssigmentDto
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Gestion des Garants", description = "Endpoints pour la gestion des assignations de garant dans le système VisApp Famiglia")
public class GuarantAssignmentController {

    /** Service de gestion des assignations de garant */
    private final GuarantAssignmentService service;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final VisaDossierRepository visaDossierRepository;
    private final GuarantAssignmentRepository guarantAssignmentRepository;

    /**
     * Assigne un garant à un dossier de visa spécifique.
     *
     * <p>Cet endpoint permet aux agents et administrateurs de créer une nouvelle
     * assignation de garant en spécifiant le dossier de visa et l'utilisateur
     * garant. L'assignation est créée en statut ASSIGNED, nécessitant une
     * réponse du garant.</p>
     *
     * <p>Le processus d'assignation inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification des données de la requête</li>
     *   <li><strong>Authentification :</strong> Vérification du rôle AGENT ou ADMIN</li>
     *   <li><strong>Création :</strong> Initialisation de l'assignation avec statut ASSIGNED</li>
     *   <li><strong>Association :</strong> Liaison entre le garant et le dossier</li>
     *   <li><strong>Réponse :</strong> Retour des informations de l'assignation créée</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>L'utilisateur doit être authentifié et avoir le rôle AGENT ou ADMIN</li>
     *   <li>L'identifiant du garant est obligatoire et doit être valide</li>
     *   <li>Le dossier de visa doit exister dans le système</li>
     *   <li>Le statut initial est toujours ASSIGNED</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle AGENT ou ADMIN requis ({@code hasAnyRole('AGENT','ADMIN')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Validation des données d'entrée</li>
     * </ul></p>
     *
     * @param dossierId L'identifiant du dossier de visa auquel assigner le garant
     * @param request Les données d'assignation (identifiant du garant)
     * @return ResponseEntity contenant les informations de l'assignation créée
     */
    @PostMapping("/api/v1/dossiers/{dossierId}/assign-guarant")
    @PreAuthorize("hasAnyRole('ROLE_AGENT','ROLE_ADMIN')")
    @Operation(
            summary = "Assigner un garant à un dossier de visa",
            description = "Crée une nouvelle assignation de garant pour un dossier de visa spécifique. " +
                    "Seuls les agents et administrateurs peuvent créer des assignations. " +
                    "L'assignation est créée avec le statut ASSIGNED.",
            tags = {"Assignation de Garant"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Garant assigné avec succès",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = GuarantAssigmentDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Données de requête invalides"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Accès refusé - Rôle insuffisant"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Dossier de visa ou garant non trouvé"
            )
    })
    public ResponseEntity<GuarantAssigmentDto> assign(
            @Parameter(description = "Identifiant du dossier de visa", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID dossierId,
            @Parameter(description = "Données d'assignation du garant", required = true)
            @RequestBody @Valid AssigmentGuarantRequest request) {
        GuarantAssignment guarantAssignment = service.assign(dossierId, request.getGuarantId());
        return ResponseEntity.ok(toDto(guarantAssignment));
    }

    /**
     * Met à jour le statut d'une assignation de garant.
     *
     * <p>Cet endpoint permet aux garants et administrateurs de mettre à jour
     * le statut d'une assignation de garant selon les décisions prises.
     * Les transitions de statut suivent le workflow métier défini.</p>
     *
     * <p>Le processus de mise à jour inclut :
     * <ul>
     *   <li><strong>Authentification :</strong> Vérification du rôle GARANT ou ADMIN</li>
     *   <li><strong>Validation :</strong> Vérification des paramètres de la requête</li>
     *   <li><strong>Mise à jour :</strong> Changement de statut de l'assignation</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications</li>
     *   <li><strong>Réponse :</strong> Retour des informations mises à jour</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seules les assignations existantes peuvent être mises à jour</li>
     *   <li>Les transitions de statut respectent le workflow métier</li>
     *   <li>Le statut final détermine les permissions d'accès</li>
     *   <li>Les mises à jour sont tracées pour audit</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle GARANT ou ADMIN requis ({@code hasAnyRole('GARANT','ADMIN')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Accès limité aux assignations appropriées</li>
     * </ul></p>
     *
     * <p><strong>Note :</strong> Cette implémentation actuelle ne vérifie
     * pas que l'assignation appartient au garant connecté. Pour une
     * sécurité renforcée, il serait recommandé d'ajouter une vérification
     * de propriété ou d'utiliser des contrôles d'accès plus granulaires.</p>
     *
     * @param id L'identifiant de l'assignation de garant à mettre à jour
     * @param status Le nouveau statut à assigner
     * @param guarant L'utilisateur garant authentifié (pour validation future)
     * @return ResponseEntity contenant les informations de l'assignation mise à jour
     */
    @PostMapping("/api/v1/guarant-assignments/{id}/status")
    @PreAuthorize("hasAnyRole('ROLE_GARANT','ROLE_ADMIN')")
    @Operation(
            summary = "Mettre à jour le statut d'une assignation de garant",
            description = "Met à jour le statut d'une assignation de garant existante. " +
                    "Seuls les garants et administrateurs peuvent modifier les statuts. " +
                    "Les transitions de statut respectent le workflow métier défini.",
            tags = {"Gestion des Statuts"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statut mis à jour avec succès",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = GuarantAssigmentDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Statut invalide ou transition non autorisée"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Accès refusé - Rôle insuffisant"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Assignation de garant non trouvée"
            )
    })
    public ResponseEntity<GuarantAssigmentDto> update(
            @Parameter(description = "Identifiant de l'assignation de garant", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            @Parameter(description = "Nouveau statut de l'assignation", required = true, schema = @Schema(allowableValues = {"ASSIGNED", "ACCEPTED", "REJECTED", "COMPLETED"}))
            @RequestParam AssignmentStatus status,
            @Parameter(description = "Utilisateur garant authentifié", hidden = true)
            @AuthenticationPrincipal User guarant) {
        // Le service vérifie que `guarant` est bien l'assignataire (ou ADMIN), sinon 403.
        GuarantAssignment assignment = service.updateStatus(id, status, guarant);
        return  ResponseEntity.ok(toDto(assignment));
    }

    /**
     * Récupère toutes les assignations de garant pour l'utilisateur connecté.
     * Retourne les informations des étudiants assignés (sans accès au dossier).
     *
     * <p>Cet endpoint permet aux utilisateurs avec le rôle GARANT de consulter
     * toutes leurs assignations de garant existantes, quel que soit leur statut.
     * Il fournit une vue complète des engagements et responsabilités du garant.</p>
     *
     * <p>Le processus de récupération inclut :
     * <ul>
     *   <li><strong>Authentification :</strong> Vérification du rôle GARANT</li>
     *   <li><strong>Recherche :</strong> Récupération de toutes les assignations du garant</li>
     *   <li><strong>Transformation :</strong> Conversion en DTOs pour la réponse</li>
     *   <li><strong>Filtrage :</strong> Sécurisation des informations sensibles</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle GARANT requis ({@code hasRole('GARANT')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Accès limité aux assignations du garant connecté</li>
     *   <li>Pas d'accès aux détails du dossier, seulement aux informations de l'étudiant</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage :</strong>
     * <ul>
     *   <li>Tableau de bord garant affichant tous ses engagements</li>
     *   <li>Gestion de la charge de travail et des responsabilités</li>
     *   <li>Suivi de l'état des assignations actives</li>
     *   <li>Support des fonctionnalités de reporting personnel</li>
     * </ul></p>
     *
     * @param guarant L'utilisateur garant authentifié
     * @return Liste de toutes les assignations de garant pour ce garant avec les informations des étudiants
     */
    @GetMapping("/api/v1/guarant-assignments/my-students")
    @PreAuthorize("hasRole('ROLE_GARANT')")
    @Operation(
            summary = "Récupérer mes étudiants assignés",
            description = "Récupère toutes les assignations de garant pour l'utilisateur connecté avec les informations des étudiants. " +
                    "Seuls les utilisateurs avec le rôle GARANT peuvent accéder à leurs assignations. " +
                    "Retourne une liste complète des étudiants assignés (sans accès au dossier).",
            tags = {"Consultation des Assignations"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Liste des étudiants assignés récupérée avec succès"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Accès refusé - Rôle GARANT requis"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Non authentifié"
            )
    })
    public List<Map<String, Object>> myAssignedStudents(
            @Parameter(description = "Utilisateur garant authentifié", hidden = true)
            @AuthenticationPrincipal User guarant) {
        List<GuarantAssignment> assignments = service.listForGuarant(guarant);
        return assignments.stream()
                .filter(assignment -> assignment.getStatus() == AssignmentStatus.ASSIGNED 
                        || assignment.getStatus() == AssignmentStatus.ACCEPTED)
                .map(assignment -> {
                    Map<String, Object> studentMap = new java.util.HashMap<>();
                    User student = assignment.getDossier().getOwner();
                    studentMap.put("assignmentId", assignment.getId());
                    studentMap.put("studentId", student.getId());
                    studentMap.put("studentFirstName", student.getFirstName());
                    studentMap.put("studentLastName", student.getLastName());
                    studentMap.put("studentEmail", student.getEmail());
                    studentMap.put("status", assignment.getStatus().name());
                    studentMap.put("assignedAt", assignment.getAssignedAt() != null ? assignment.getAssignedAt().toString() : null);
                    return studentMap;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Récupère le garant assigné à l'étudiant connecté.
     *
     * <p>Cet endpoint permet aux étudiants de consulter leur garant assigné,
     * s'il en existe un. Il recherche dans tous les dossiers de l'étudiant
     * pour trouver une assignation active (ASSIGNED ou ACCEPTED).</p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle ETUDIANT requis ({@code hasRole('ROLE_ETUDIANT')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Accès limité aux assignations de l'étudiant connecté</li>
     * </ul></p>
     *
     * @param student L'étudiant authentifié
     * @return ResponseEntity contenant les informations du garant assigné ou null si aucun
     */
    @GetMapping("/api/v1/guarant-assignments/my-guarantor")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(
            summary = "Récupérer mon garant assigné",
            description = "Récupère le garant assigné à l'étudiant connecté. " +
                    "Seuls les étudiants peuvent accéder à cette information. " +
                    "Retourne null si aucun garant n'est assigné.",
            tags = {"Consultation des Assignations"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Garant assigné récupéré avec succès (peut être null)"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Accès refusé - Rôle ETUDIANT requis"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Non authentifié"
            )
    })
    public ResponseEntity<Map<String, Object>> myAssignedGuarantor(
            @Parameter(description = "Étudiant authentifié", hidden = true)
            @AuthenticationPrincipal User student) {
        // Trouver tous les dossiers de l'étudiant
        List<it.vistafamiglia.dossier.entity.VisaDossier> dossiers = visaDossierRepository.findByOwner(student);
        
        // Chercher une assignation active dans les dossiers de l'étudiant
        Optional<GuarantAssignment> activeAssignment = dossiers.stream()
                .flatMap(dossier -> guarantAssignmentRepository.findByDossier(dossier).stream())
                .filter(assignment -> assignment.getStatus() == AssignmentStatus.ASSIGNED 
                        || assignment.getStatus() == AssignmentStatus.ACCEPTED)
                .findFirst();
        
        if (activeAssignment.isPresent()) {
            GuarantAssignment assignment = activeAssignment.get();
            User guarantor = assignment.getGuarant();
            Map<String, Object> guarantorMap = new java.util.HashMap<>();
            guarantorMap.put("guarantorId", guarantor.getId());
            guarantorMap.put("guarantorFirstName", guarantor.getFirstName());
            guarantorMap.put("guarantorLastName", guarantor.getLastName());
            guarantorMap.put("guarantorEmail", guarantor.getEmail());
            guarantorMap.put("status", assignment.getStatus().name());
            guarantorMap.put("assignedAt", assignment.getAssignedAt() != null ? assignment.getAssignedAt().toString() : null);
            return ResponseEntity.ok(guarantorMap);
        } else {
            return ResponseEntity.ok(null);
        }
    }

    /**
     * Convertit une entité GuarantorAssignment en DTO GuarantorAssignmentDto pour l'exposition via l'API.
     *
     * <p>Cette méthode privée effectue la transformation des entités GuarantorAssignment
     * vers les DTOs GuarantorAssignmentDto, garantissant que seules les informations
     * appropriées sont exposées aux clients de l'API.</p>
     *
     * <p>Le mapping inclut :
     * <ul>
     *   <li><strong>Identifiants :</strong> ID de l'assignation, ID du dossier, ID du garant</li>
     *   <li><strong>Statut :</strong> État actuel de l'assignation</li>
     *   <li><strong>Timestamp :</strong> Date et heure d'assignation</li>
     * </ul></p>
     *
     * <p><strong>Informations exclues pour la sécurité :</strong>
     * <ul>
     *   <li>Détails complets des entités User (garant)</li>
     *   <li>Détails complets des entités VisaDossier</li>
     *   <li>Informations personnelles sensibles</li>
     *   <li>Métadonnées internes du système</li>
     * </ul></p>
     *
     * <p>Cette approche garantit que les informations sensibles ne sont pas
     * exposées via l'API, tout en fournissant les informations essentielles
     * nécessaires au client pour la gestion des assignations de garant.</p>
     *
     * @param guarent L'entité GuarantorAssignment à convertir
     * @return Le DTO GuarantorAssignmentDto correspondant avec les informations publiques
     */
    private GuarantAssigmentDto toDto(GuarantAssignment guarent) {
        return new GuarantAssigmentDto(guarent.getId(), guarent.getDossier().getId(), guarent.getGuarant().getId(), guarent.getStatus(), guarent.getAssignedAt());
    }

    /**
     * Liste tous les utilisateurs ayant le rôle GARANT.
     *
     * <p>Accessible aux rôles ADMIN et AGENT.</p>
     */
    @GetMapping("/api/v1/guarant-assignments/guarants")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_AGENT')")
    @Operation(
            summary = "Lister tous les garants",
            description = "Retourne la liste de tous les utilisateurs ayant le rôle GARANT.",
            tags = {"Consultation des Assignations"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des garants",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class)))
    })
    public List<UserDto> listAllGuarants() {
        return userRepository.findAllGuarantors().stream().map(userMapper::toDto).toList();
    }

    /**
     * Consulte son propre profil garant.
     */
    @GetMapping("/api/v1/guarant-assignments/profile")
    @PreAuthorize("hasRole('ROLE_GARANT')")
    @Operation(summary = "Mon profil garant", description = "Retourne le profil de l'utilisateur garant connecté")
    public ResponseEntity<UserDto> getGuarantProfile(@AuthenticationPrincipal User user) {
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    /**
     * Met à jour le profil basique du garant connecté (prénom, nom, langue).
     */
    @PatchMapping("/api/v1/guarant-assignments/profile")
    @PreAuthorize("hasRole('ROLE_GARANT')")
    @Operation(summary = "Mettre à jour mon profil garant", description = "Met à jour firstName, lastName, preferredLocale du garant connecté")
    public ResponseEntity<UserDto> updateGuarantProfile(@AuthenticationPrincipal User user,
                                                        @RequestBody UpdateGuarantProfileRequest req) {
        if (req.firstName() != null) user.setFirstName(req.firstName());
        if (req.lastName() != null) user.setLastName(req.lastName());
        if (req.preferredLocale() != null) user.setPreferredLocale(req.preferredLocale());
        var saved = userRepository.save(user);
        return ResponseEntity.ok(userMapper.toDto(saved));
    }

    /**
     * Supprime le profil garant en retirant le rôle ROLE_GARANT de l'utilisateur.
     */
    @DeleteMapping("/api/v1/guarant-assignments/profile")
    @PreAuthorize("hasRole('ROLE_GARANT')")
    @Operation(summary = "Supprimer mon profil garant", description = "Retire le rôle GARANT de l'utilisateur connecté")
    public ResponseEntity<Void> deleteGuarantProfile(@AuthenticationPrincipal User user) {
        if (user.getRoles() != null) {
            user.getRoles().remove(RoleName.ROLE_GARANT);
            userRepository.save(user);
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Requête partielle pour mise à jour du profil garant.
     */
    public record UpdateGuarantProfileRequest(String firstName, String lastName, String preferredLocale) {}
}
