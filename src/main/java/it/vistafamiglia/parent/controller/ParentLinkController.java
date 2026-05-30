package it.vistafamiglia.parent.controller;

import it.vistafamiglia.parent.dto.CreateParentLinkRequest;
import it.vistafamiglia.parent.dto.ParentLinkDto;
import it.vistafamiglia.parent.dto.ParentLinkEnrichedDto;
import it.vistafamiglia.parent.entity.ParentLink;
import it.vistafamiglia.parent.service.ParentLinkService;
import it.vistafamiglia.user.dto.UserDto;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.entity.RoleName;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import it.vistafamiglia.parent.repository.ParentLinkRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Contrôleur REST pour la gestion des liens de parenté dans le système VisApp Famiglia.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux utilisateurs de gérer
 * leurs relations familiales : création de liens, consultation des relations
 * existantes et vérification des liens par les agents et administrateurs.</p>
 *
 * <p>Les fonctionnalités principales incluent :
 * <ul>
 *   <li><strong>Création de liens :</strong> Demande de liaison parent-enfant</li>
 *   <li><strong>Consultation :</strong> Récupération des liens existants</li>
 *   <li><strong>Vérification :</strong> Approbation/rejet par les agents</li>
 *   <li><strong>Sécurité :</strong> Contrôles d'authentification et d'autorisation par rôle</li>
 * </ul></p>
 *
 * <p>Le contrôleur utilise des annotations de sécurité Spring Security pour
 * garantir que seuls les utilisateurs avec les rôles appropriés peuvent
 * accéder aux fonctionnalités correspondantes. Il respecte également les
 * bonnes pratiques REST et gère les relations familiales de manière sécurisée.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see ParentLinkService
 * @see CreateParentLinkRequest
 * @see ParentLinkDto
 */
@RestController
@RequestMapping("/api/v1/parent-links")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Parent Links", description = "Endpoints pour gérer les liens parent-enfant")
public class ParentLinkController {

    /** Service de gestion des liens de parenté */
    private final ParentLinkService parentLinkService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ParentLinkRepository parentLinkRepository;

    /**
     * Crée un nouveau lien de parenté pour l'utilisateur parent connecté.
     *
     * <p>Cet endpoint permet aux utilisateurs avec le rôle PARENT de créer
     * un nouveau lien de parenté avec un étudiant spécifique. Le lien est
     * créé en statut PENDING, nécessitant une vérification par un agent
     * ou administrateur avant activation.</p>
     *
     * <p>Le processus de création inclut :
     * <ul>
     *   <li><strong>Validation :</strong> Vérification des données de la requête</li>
     *   <li><strong>Authentification :</strong> Vérification du rôle PARENT</li>
     *   <li><strong>Création :</strong> Initialisation du lien avec statut PENDING</li>
     *   <li><strong>Association :</strong> Liaison entre le parent et l'enfant</li>
     *   <li><strong>Réponse :</strong> Retour des informations du lien créé</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>L'utilisateur doit être authentifié et avoir le rôle PARENT</li>
     *   <li>L'identifiant de l'enfant est obligatoire et doit être valide</li>
     *   <li>Le statut initial est toujours PENDING</li>
     *   <li>Le lien nécessite une vérification avant activation</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle PARENT requis ({@code hasRole('PARENT')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Validation des données d'entrée</li>
     * </ul></p>
     *
     * @param parent L'utilisateur parent authentifié qui crée le lien
     * @param request Les données de création du lien (identifiant de l'enfant)
     * @return ResponseEntity contenant les informations du lien créé
     */
    @PostMapping
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Créer un lien parent-enfant", description = "Crée un lien de parenté (statut PENDING) pour le parent connecté")
    public ResponseEntity<ParentLinkDto> create(@AuthenticationPrincipal User parent, @RequestBody @Valid CreateParentLinkRequest request) {
        ParentLink link = parentLinkService.create(parent, request.getChildUserId());
        return ResponseEntity.ok(toDto(link));
    }

    /**
     * Crée un lien parent-enfant en utilisant l'email de l'enfant.
     */
    @PostMapping("/by-email")
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Créer un lien parent-enfant par email", description = "Crée un lien de parenté en utilisant l'email de l'enfant. Accepte optionnellement relationship et message.")
    public ResponseEntity<?> createByEmail(@AuthenticationPrincipal User parent, @RequestBody Map<String, String> request) {
        log.debug("Endpoint /by-email appelé - Parent: {}", parent != null ? parent.getEmail() : "null");
        try {
            String childEmail = request.get("childEmail");
            if (childEmail == null || childEmail.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "L'email de l'enfant est requis"));
            }

            // Champs optionnels : compatibilité ascendante (clients existants n'envoient que childEmail)
            String relationship = request.get("relationship");
            String message = request.get("message");

            User child = userRepository.findByEmail(childEmail.trim())
                .orElseThrow(() -> new RuntimeException("Aucun étudiant trouvé avec l'email: " + childEmail));

            // Vérifier que l'utilisateur a le rôle ETUDIANT
            if (!child.getRoles().contains(RoleName.ROLE_ETUDIANT)) {
                return ResponseEntity.badRequest().body(Map.of("error", "L'utilisateur avec l'email " + childEmail + " n'est pas un étudiant"));
            }

            // Vérifier qu'un lien n'existe pas déjà
            if (parentLinkRepository.existsByParentAndChildAndStatus(parent, child, it.vistafamiglia.parent.entity.VerificationStatus.PENDING) ||
                parentLinkRepository.existsByParentAndChildAndStatus(parent, child, it.vistafamiglia.parent.entity.VerificationStatus.VERIFIED)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Un lien existe déjà avec cet enfant"));
            }

            ParentLink link = parentLinkService.create(parent, child.getId());

            // Persiste les méta-données si fournies (validation simple : non vides)
            boolean metaChanged = false;
            if (relationship != null && !relationship.trim().isEmpty()) {
                link.setRelationship(relationship.trim());
                metaChanged = true;
            }
            if (message != null && !message.trim().isEmpty()) {
                // Tronquer à 1000 pour respecter la contrainte de colonne
                String trimmed = message.trim();
                link.setMessage(trimmed.length() > 1000 ? trimmed.substring(0, 1000) : trimmed);
                metaChanged = true;
            }
            if (metaChanged) {
                parentLinkRepository.save(link);
            }

            log.debug("Lien créé avec succès - ID: {}, Parent: {}, Enfant: {}, Relation: {}",
                    link.getId(), parent.getEmail(), child.getEmail(), relationship);
            return ResponseEntity.ok(toDto(link));
        } catch (RuntimeException e) {
            log.warn("Erreur lors de la création du lien: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur inattendue: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lors de la création du lien"));
        }
    }

    /**
     * Récupère tous les liens de parenté où l'utilisateur connecté est le parent.
     *
     * <p>Cet endpoint permet aux utilisateurs avec le rôle PARENT de consulter
     * tous leurs liens de parenté existants, quel que soit leur statut de
     * vérification. Il fournit une vue complète des relations familiales.</p>
     *
     * <p>Le processus de récupération inclut :
     * <ul>
     *   <li><strong>Authentification :</strong> Vérification du rôle PARENT</li>
     *   <li><strong>Recherche :</strong> Récupération de tous les liens du parent</li>
     *   <li><strong>Transformation :</strong> Conversion en DTOs pour la réponse</li>
     *   <li><strong>Filtrage :</strong> Sécurisation des informations sensibles</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle PARENT requis ({@code hasRole('PARENT')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Accès limité aux liens du parent connecté</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage :</strong>
     * <ul>
     *   <li>Tableau de bord parental affichant tous les enfants</li>
     *   <li>Gestion des relations familiales multiples</li>
     *   <li>Suivi des demandes de liaison en attente</li>
     *   <li>Vérification des liens actifs et vérifiés</li>
     * </ul></p>
     *
     * @param parent L'utilisateur parent authentifié
     * @return Liste de tous les liens de parenté où l'utilisateur est le parent
     */
    @GetMapping("/parent/parent")
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Lister mes liens en tant que parent", description = "Retourne tous les liens où je suis le parent avec les informations de l'enfant")
    public List<ParentLinkEnrichedDto> myAsParent(@AuthenticationPrincipal User parent) {
        return parentLinkService.listForParent(parent).stream().map(this::toEnrichedDto).toList();
    }

    /**
     * Récupère tous les liens de parenté où l'utilisateur connecté est l'enfant.
     *
     * <p>Cet endpoint permet aux utilisateurs avec le rôle ETUDIANT de consulter
     * tous leurs liens de parenté existants, quel que soit leur statut de
     * vérification. Il fournit une vue complète des relations familiales.</p>
     *
     * <p>Le processus de récupération inclut :
     * <ul>
     *   <li><strong>Authentification :</strong> Vérification du rôle ETUDIANT</li>
     *   <li><strong>Recherche :</strong> Récupération de tous les liens de l'enfant</li>
     *   <li><strong>Transformation :</strong> Conversion en DTOs pour la réponse</li>
     *   <li><strong>Filtrage :</strong> Sécurisation des informations sensibles</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle ETUDIANT requis ({@code hasRole('ETUDIANT')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Accès limité aux liens de l'enfant connecté</li>
     * </ul></p>
     *
     * <p><strong>Cas d'usage :</strong>
     * <ul>
     *   <li>Tableau de bord étudiant affichant tous les parents</li>
     *   <li>Gestion des demandes de liaison en attente</li>
     *   <li>Suivi des relations familiales actives</li>
     *   <li>Communication avec les parents liés</li>
     * </ul></p>
     *
     * @param child L'utilisateur enfant (étudiant) authentifié
     * @return Liste de tous les liens de parenté où l'utilisateur est l'enfant
     */
    @GetMapping("/parent/child")
    @PreAuthorize("hasRole('ROLE_ETUDIANT')")
    @Operation(summary = "Lister mes liens en tant qu'enfant", description = "Retourne tous les liens où je suis l'enfant")
    public List<ParentLinkDto> myAsChild(@AuthenticationPrincipal User child) {
        return parentLinkService.listForChild(child).stream().map(this::toDto).toList();
    }

    /**
     * Liste tous les liens de parenté (ADMIN/AGENT).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_AGENT')")
    @Operation(summary = "Lister tous les liens parent-enfant", description = "Retourne tous les liens de parenté")
    public ResponseEntity<List<ParentLinkDto>> listAll() {
        var links = parentLinkService.getAll();
        var dtos = links.stream().map(this::toDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Met à jour le profil basique du parent connecté (prénom, nom, langue).
     */
    @PatchMapping("/profile")
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Mettre à jour mon profil parent", description = "Met à jour firstName, lastName, preferredLocale du parent connecté")
    public ResponseEntity<UserDto> updateParentProfile(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateParentProfileRequest req) {
        if (req.firstName() != null) user.setFirstName(req.firstName());
        if (req.lastName() != null) user.setLastName(req.lastName());
        if (req.preferredLocale() != null) user.setPreferredLocale(req.preferredLocale());
        var saved = userRepository.save(user);
        // Utiliser le mapper pour la conversion
        var dto = userMapper.toDto(saved);
        return ResponseEntity.ok(dto);
    }

    /**
     * Supprime le profil parent en retirant le rôle ROLE_PARENT de l'utilisateur.
     */
    @DeleteMapping("/profile")
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Supprimer mon profil parent", description = "Retire le rôle PARENT de l'utilisateur connecté")
    public ResponseEntity<Void> deleteParentProfile(@AuthenticationPrincipal User user) {
        if (user.getRoles() != null) {
            user.getRoles().remove(RoleName.ROLE_PARENT);
            userRepository.save(user);
        }
        return ResponseEntity.noContent().build();
    }

    /** Request body pour mise à jour partielle du profil parent. */
    public record UpdateParentProfileRequest(String firstName, String lastName, String preferredLocale) {}

    /**
     * Vérifie et approuve ou rejette un lien de parenté.
     *
     * <p>Cet endpoint permet aux agents et administrateurs de vérifier
     * un lien de parenté et de le passer au statut VERIFIED ou REJECTED.
     * La vérification inclut l'enregistrement du timestamp de décision.</p>
     *
     * <p>Le processus de vérification inclut :
     * <ul>
     *   <li><strong>Authentification :</strong> Vérification du rôle AGENT ou ADMIN</li>
     *   <li><strong>Récupération :</strong> Obtention du lien par ID</li>
     *   <li><strong>Validation :</strong> Vérification que le lien peut être vérifié</li>
     *   <li><strong>Transition :</strong> Changement de statut selon la décision</li>
     *   <li><strong>Persistance :</strong> Sauvegarde des modifications</li>
     * </ul></p>
     *
     * <p><strong>Règles métier :</strong>
     * <ul>
     *   <li>Seuls les liens en statut PENDING peuvent être vérifiés</li>
     *   <li>La vérification est irréversible (pas de retour à PENDING)</li>
     *   <li>La date de vérification est automatiquement enregistrée</li>
     *   <li>Le statut final détermine l'accès parental aux informations</li>
     * </ul></p>
     *
     * <p><strong>Contrôles de sécurité :</strong>
     * <ul>
     *   <li>Rôle AGENT ou ADMIN requis ({@code hasAnyRole('AGENT','ADMIN')})</li>
     *   <li>Authentification obligatoire</li>
     *   <li>Accès aux liens de tous les utilisateurs</li>
     * </ul></p>
     *
     * <p><strong>Implications après vérification :</strong>
     * <ul>
     *   <li><strong>VERIFIED :</strong> Le parent peut accéder aux informations de l'enfant</li>
     *   <li><strong>REJECTED :</strong> La relation n'est pas établie</li>
     *   <li>Des notifications sont envoyées aux parties concernées</li>
     *   <li>Le workflow de vérification est terminé</li>
     * </ul></p>
     *
     * @param id L'identifiant du lien de parenté à vérifier
     * @param approve {@code true} pour approuver, {@code false} pour rejeter
     * @return ResponseEntity contenant les informations du lien mis à jour
     */
    @PostMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('ROLE_AGENT','ROLE_ADMIN')")
    @Operation(summary = "Vérifier un lien de parenté", description = "Approuve ou rejette un lien (AGENT/ADMIN)")
    public ResponseEntity<ParentLinkDto> verify(@PathVariable UUID id, @RequestParam boolean approve) {
        // Vérifier le lien (modifie le statut)
        parentLinkService.verify(id, approve);
        
        // Recharger le lien avec ses relations dans une nouvelle transaction pour éviter les problèmes de lazy loading
        var linkWithRelations = parentLinkRepository.findByIdWithRelations(id)
            .orElseThrow(() -> new RuntimeException("Lien de parenté non trouvé après vérification"));
        
        return ResponseEntity.ok(toDto(linkWithRelations));
    }

    /**
     * Convertit une entité ParentLink en DTO ParentLinkDto pour l'exposition via l'API.
     *
     * <p>Cette méthode privée effectue la transformation des entités ParentLink
     * vers les DTOs ParentLinkDto, garantissant que seules les informations
     * appropriées sont exposées aux clients de l'API.</p>
     *
     * <p>Le mapping inclut :
     * <ul>
     *   <li><strong>Identifiants :</strong> ID du lien, ID du parent, ID de l'enfant</li>
     *   <li><strong>Statut :</strong> État de vérification du lien</li>
     *   <li><strong>Timestamp :</strong> Date et heure de vérification</li>
     * </ul></p>
     *
     * <p><strong>Informations exclues pour la sécurité :</strong>
     * <ul>
     *   <li>Détails complets des entités User (parent et enfant)</li>
     *   <li>Informations personnelles sensibles</li>
     *   <li>Métadonnées internes du système</li>
     * </ul></p>
     *
     * <p>Cette approche garantit que les informations sensibles ne sont pas
     * exposées via l'API, tout en fournissant les informations essentielles
     * nécessaires au client pour la gestion des liens de parenté.</p>
     *
     * @param link L'entité ParentLink à convertir
     * @return Le DTO ParentLinkDto correspondant avec les informations publiques
     */
    private ParentLinkDto toDto(ParentLink link) {
        // Les relations sont déjà chargées via findByIdWithRelations dans verify()
        UUID parentId = link.getParent() != null ? link.getParent().getId() : null;
        UUID childId = link.getChild() != null ? link.getChild().getId() : null;
        return new ParentLinkDto(link.getId(), parentId, childId, link.getStatus(), link.getVerifiedAt());
    }

    /**
     * Convertit une entité ParentLink en DTO enrichi avec les informations de l'enfant.
     * Utilisé pour l'interface parent afin d'afficher les noms des enfants.
     *
     * @param link L'entité ParentLink à convertir
     * @return Le DTO ParentLinkEnrichedDto avec les informations de l'enfant
     */
    private ParentLinkEnrichedDto toEnrichedDto(ParentLink link) {
        User child = link.getChild();
        return new ParentLinkEnrichedDto(
            link.getId(),
            link.getParent().getId(),
            child.getId(),
            new ParentLinkEnrichedDto.ChildInfo(
                child.getId(),
                child.getFirstName() != null ? child.getFirstName() : "",
                child.getLastName() != null ? child.getLastName() : "",
                child.getEmail() != null ? child.getEmail() : ""
            ),
            link.getStatus(),
            link.getVerifiedAt()
        );
    }
}
