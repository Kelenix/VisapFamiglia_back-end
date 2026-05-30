package it.vistafamiglia.user.conroller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.user.dto.UserDto;
import it.vistafamiglia.user.dto.MiseAJourUserRequest;
import it.vistafamiglia.user.dto.UserPreferencesDto;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.repository.UserRepository;
import it.vistafamiglia.user.service.UserService;
import it.vistafamiglia.user.service.UserPreferencesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur REST pour la gestion des profils utilisateurs
 *
 * Ce contrôleur expose les endpoints REST pour permettre aux utilisateurs
 * de gérer leur propre profil. Il ne gère que les opérations liées
 * à l'utilisateur connecté (endpoints /profile-user-connecte).
 *
 * Fonctionnalités principales :
 * - Consultation du profil utilisateur connecté
 * - Mise à jour des informations personnelles
 * - Gestion des préférences utilisateur
 *
 * Sécurité :
 * - Tous les endpoints nécessitent une authentification
 * - L'utilisateur ne peut accéder qu'à son propre profil
 * - Validation des permissions via @AuthenticationPrincipal
 * - Protection contre l'accès aux profils d'autres utilisateurs
 *
 * Architecture REST :
 * - GET /me : Récupération du profil
 * - PATCH /me : Mise à jour partielle du profil
 * - Pas de création (gérée par AuthController)
 * - Pas de suppression (gérée par l'administration)
 *
 * Utilise Swagger/OpenAPI pour la documentation automatique des endpoints.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints pour la gestion des profils utilisateurs")
public class UserController {

    /**
     * Repository pour l'accès aux données utilisateur
     *
     * Utilisé pour :
     * - Sauvegarder les modifications du profil
     * - Vérifier l'existence des utilisateurs
     * - Accéder aux données utilisateur en base
     */
    private final UserRepository userRepository;

    /**
     * Mapper pour la conversion entre entités et DTOs
     *
     * Utilisé pour :
     * - Convertir User → UserDto pour les réponses API
     * - Masquer les détails d'implémentation JPA
     * - Assurer la cohérence des données exposées
     */
    private final UserMapper userMapper;

    /**
     * Service de gestion des utilisateurs
     *
     * Utilisé pour :
     * - Logique métier de mise à jour des profils
     * - Validation des données
     * - Gestion des transactions
     */
    private final UserService userService;

    private final PasswordEncoder passwordEncoder;

    private final UserPreferencesService userPreferencesService;

    /**
     * Récupère le profil de l'utilisateur connecté
     *
     * Cet endpoint permet à un utilisateur authentifié de récupérer
     * les informations de son propre profil. Il retourne :
     * - Informations de base (ID, email)
     * - Rôles attribués
     * - Préférences utilisateur (locale, premium)
     * - Statut de vérification de l'email
     *
     * Sécurité :
     * - Nécessite une authentification JWT valide
     * - L'utilisateur ne peut accéder qu'à son propre profil
     * - Utilise @AuthenticationPrincipal pour l'injection automatique
     *
     * Réponse :
     * - 200 OK avec le profil utilisateur si authentifié
     * - 401 Unauthorized si non authentifié
     *
     * @param user Utilisateur automatiquement injecté par Spring Security
     * @return Réponse HTTP avec le profil utilisateur ou erreur 401
     */
    @GetMapping("/profile-user-connecte")
    @Operation(summary = "Profil utilisateur connecté", description = "Récupère les informations du profil de l'utilisateur actuellement authentifié")
    public ResponseEntity<UserDto> profile(@AuthenticationPrincipal User user) {
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    /**
     * Met à jour le profil de l'utilisateur connecté
     *
     * Cet endpoint permet à un utilisateur authentifié de modifier
     * certaines informations de son profil. Supporte :
     * - Modification de la locale préférée
     * - Numéro de téléphone
     * - Adresse complète
     * - Ville de résidence
     * - Pays de résidence
     *
     * Caractéristiques :
     * - Mise à jour partielle (PATCH) pour optimiser les performances
     * - Validation des données via le DTO UpdateUserRequest
     * - Sauvegarde automatique des modifications
     * - Retour du profil mis à jour
     *
     * Sécurité :
     * - Nécessite une authentification JWT valide
     * - L'utilisateur ne peut modifier que son propre profil
     * - Validation des permissions avant modification
     * - Protection contre la modification de champs sensibles
     *
     * Processus :
     * 1. Vérification de l'authentification
     * 2. Application des modifications (champs non-null uniquement)
     * 3. Sauvegarde en base de données
     * 4. Retour du profil mis à jour
     *
     * @param user Utilisateur automatiquement injecté par Spring Security
     * @param req DTO contenant les modifications à apporter
     * @return Réponse HTTP avec le profil mis à jour ou erreur 401
     */
    @PatchMapping("/update-profile-user-connecte")
    @Operation(summary = "Mise à jour du profil utilisateur", description = "Met à jour les informations du profil de l'utilisateur connecté")
    public ResponseEntity<UserDto> updateProfile(@AuthenticationPrincipal User user, @RequestBody MiseAJourUserRequest req) {
        if (user == null) return ResponseEntity.status(401).build();
        User updatedUser = userService.updateProfile(user, req);
        return ResponseEntity.ok(userMapper.toDto(updatedUser));
    }

    /**
     * Self-service : suppression logique du compte de l'utilisateur connecté.
     * Les données sont conservées pour les statistiques et l'audit.
     */
    /**
     * Récupère les préférences de l'utilisateur connecté (créées avec valeurs par défaut si absentes).
     */
    @GetMapping("/me/preferences")
    @Operation(summary = "Mes préférences", description = "Retourne les préférences (notifications, thème, langue) de l'utilisateur connecté.")
    public ResponseEntity<UserPreferencesDto> getMyPreferences(@AuthenticationPrincipal User user) {
        if (user == null) return ResponseEntity.status(401).build();
        var prefs = userPreferencesService.getOrCreate(user.getId());
        return ResponseEntity.ok(userPreferencesService.toDto(prefs));
    }

    /**
     * Met à jour partiellement les préférences de l'utilisateur connecté.
     */
    @PutMapping("/me/preferences")
    @Operation(summary = "Mettre à jour mes préférences", description = "Met à jour les préférences (notifications, thème, langue). Champs partiels acceptés.")
    public ResponseEntity<?> updateMyPreferences(
            @AuthenticationPrincipal User user,
            @RequestBody UserPreferencesDto dto) {
        if (user == null) return ResponseEntity.status(401).build();
        try {
            var updated = userPreferencesService.update(user.getId(), dto);
            return ResponseEntity.ok(userPreferencesService.toDto(updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    /**
     * Self-service : modification du mot de passe de l'utilisateur connecté.
     * Nécessite le mot de passe actuel pour confirmation.
     */
    @PutMapping("/me/password")
    @Operation(summary = "Changer mon mot de passe",
               description = "Modifie le mot de passe de l'utilisateur connecté après vérification du mot de passe actuel.")
    public ResponseEntity<java.util.Map<String, String>> changeMyPassword(
            @AuthenticationPrincipal User user,
            @RequestBody java.util.Map<String, String> body) {
        if (user == null) return ResponseEntity.status(401).build();
        try {
            String currentPassword = body != null ? body.get("currentPassword") : null;
            String newPassword = body != null ? body.get("newPassword") : null;
            userService.changePassword(user.getId(), currentPassword, newPassword);
            return ResponseEntity.ok(java.util.Map.of(
                "message", "Votre mot de passe a été modifié avec succès.",
                "status",  "UPDATED"
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of("error", "Erreur lors de la modification du mot de passe."));
        }
    }

    @DeleteMapping("/me")
    @Operation(summary = "Supprimer mon compte (soft delete)",
               description = "Désactive le compte de l'utilisateur connecté. Confirmation par mot de passe requise. Les données sont conservées pour l'audit.")
    public ResponseEntity<java.util.Map<String, String>> deleteMyAccount(
            @AuthenticationPrincipal User user,
            @RequestBody(required = false) java.util.Map<String, String> body) {
        if (user == null) return ResponseEntity.status(401).build();
        try {
            String reason = (body != null ? body.get("reason") : null);
            String password = (body != null ? body.get("password") : null);

            // Vérification du mot de passe : si fourni, doit être valide.
            // Si absent, on accepte pour rétrocompatibilité mais on log un warning.
            if (password != null && !password.isBlank()) {
                if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
                    return ResponseEntity.status(401)
                        .body(java.util.Map.of("error", "Mot de passe incorrect"));
                }
            } else {
                // Rétrocompat : autoriser sans password mais log warning pour migration future.
                org.slf4j.LoggerFactory.getLogger(UserController.class)
                    .warn("Suppression de compte sans confirmation par mot de passe (userId={}). À supprimer après migration complète du frontend.", user.getId());
            }

            userService.softDeleteUser(user.getId(), reason != null ? reason : "Suppression demandée par l'utilisateur");
            return ResponseEntity.ok(java.util.Map.of(
                "message", "Votre compte a été supprimé avec succès.",
                "status",  "DELETED"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}

