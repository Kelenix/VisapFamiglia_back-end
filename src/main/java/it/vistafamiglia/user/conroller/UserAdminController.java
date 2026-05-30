package it.vistafamiglia.user.conroller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.user.dto.UserDto;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur REST pour la gestion administrative des utilisateurs.
 *
 * <p>Ce contrôleur expose les endpoints permettant aux administrateurs de gérer
 * les utilisateurs du système VisApp Famiglia. Il fournit des fonctionnalités
 * pour lister les utilisateurs, filtrer par rôle et modifier les rôles des utilisateurs.</p>
 *
 * <p>Les endpoints sont sécurisés et nécessitent une authentification JWT valide
 * avec le rôle ADMIN. Cette restriction garantit que seuls les administrateurs
 * peuvent accéder aux fonctionnalités de gestion des utilisateurs.</p>
 *
 * <p>Le contrôleur utilise des opérations de filtrage et de mapping pour traiter
 * les données et retourner des DTOs appropriés, respectant ainsi les bonnes
 * pratiques de séparation des couches.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see /User
 * @see /UserDto
 * @see /RoleName
 * @see /UserMapper
 */

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Admin", description = "Endpoints d'administration des utilisateurs")
public class UserAdminController {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Liste tous les utilisateurs quel que soit le rôle (ADMIN uniquement).
     */
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Lister tous les utilisateurs", description = "Retourne tous les utilisateurs sous forme de UserDto")
    public ResponseEntity<List<UserDto>> listAllUsers() {
        var users = userRepository.findAll();
        var dtos = users.stream().map(userMapper::toDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Active ou desactive le statut premium d'un utilisateur (ADMIN uniquement).
     */
    @PatchMapping("/{userId}/premium")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Transactional
    @Operation(summary = "Changer le statut premium", description = "Active ou desactive le statut premium d'un utilisateur")
    public ResponseEntity<?> togglePremium(@PathVariable UUID userId, @RequestBody Map<String, Boolean> body) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouve avec l'ID: " + userId));

            Boolean premiumActive = body.get("premiumActive");
            if (premiumActive == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Le champ premiumActive est requis"));
            }

            user.setPremiumActive(premiumActive);
            userRepository.save(user);

            log.info("Statut premium de l'utilisateur {} ({}) change a: {}", user.getEmail(), userId, premiumActive);

            return ResponseEntity.ok(Map.of(
                "message", premiumActive ? "Statut premium active" : "Statut premium desactive",
                "userId", userId.toString(),
                "premiumActive", premiumActive,
                "user", userMapper.toDto(user)
            ));
        } catch (RuntimeException e) {
            log.warn("Erreur changement premium pour {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
