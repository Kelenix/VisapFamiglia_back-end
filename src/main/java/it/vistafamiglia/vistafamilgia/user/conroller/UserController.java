package it.vistafamiglia.vistafamilgia.user.conroller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.vistafamilgia.user.dto.UserDto;
import it.vistafamiglia.vistafamilgia.user.dto.MiseAJourUserRequest;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import it.vistafamiglia.vistafamilgia.user.mapper.UserMapper;
import it.vistafamiglia.vistafamilgia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints pour la gestion des profils utilisateurs")
public class UserController {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @GetMapping("/profile-user-connecte")
    @Operation(summary = "Profil utilisateur connecté", description = "Récupère les informations du profil de l'utilisateur actuellement authentifié")
    public ResponseEntity<UserDto> profile(@AuthenticationPrincipal User user) {
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @PatchMapping("/update-profile-user-connecte")
    @Operation(summary = "Mise à jour du profil utilisateur", description = "Met à jour les informations du profil de l'utilisateur connecté")
    public ResponseEntity<UserDto> updateProfile(@AuthenticationPrincipal User user, @RequestBody MiseAJourUserRequest req) {
        if (user == null) return ResponseEntity.status(401).build();
        if (req.getPreferredLocale() != null) user.setPreferredLocale(req.getPreferredLocale());
        userRepository.save(user);
        return ResponseEntity.ok(userMapper.toDto(user));
    }
}

