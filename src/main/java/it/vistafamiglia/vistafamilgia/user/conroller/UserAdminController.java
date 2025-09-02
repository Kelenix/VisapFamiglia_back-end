package it.vistafamiglia.vistafamilgia.user.conroller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.vistafamilgia.user.dto.UserDto;
import it.vistafamiglia.vistafamilgia.user.mapper.UserMapper;
import it.vistafamiglia.vistafamilgia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Admin", description = "Endpoints d'administration des utilisateurs")
public class UserAdminController {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Liste tous les utilisateurs quel que soit le rôle (ADMIN uniquement).
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister tous les utilisateurs", description = "Retourne tous les utilisateurs sous forme de UserDto")
    public ResponseEntity<List<UserDto>> listAllUsers() {
        var users = userRepository.findAll();
        var dtos = users.stream().map(userMapper::toDto).toList();
        return ResponseEntity.ok(dtos);
    }
}
