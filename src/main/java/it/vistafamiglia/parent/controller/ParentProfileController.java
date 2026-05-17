package it.vistafamiglia.parent.controller;

import it.vistafamiglia.parent.entity.ParentProfile;
import it.vistafamiglia.parent.service.ParentProfileService;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.mapper.UserMapper;
import it.vistafamiglia.user.dto.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des profils parent.
 *
 * <p>Ce contrôleur gère toutes les opérations liées aux profils parent :
 * - Récupération des informations du profil
 * - Mise à jour des informations
 * - Gestion des préférences</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/v1/parent-profile")
@RequiredArgsConstructor
@Tag(name = "Parent Profile", description = "Gestion des profils parent")
public class ParentProfileController {

    private final ParentProfileService parentProfileService;
    private final UserMapper userMapper;

    /**
     * Récupère le profil parent de l'utilisateur connecté.
     *
     * @param user L'utilisateur parent connecté
     * @return Les informations du profil parent
     */
    @GetMapping
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Récupérer mon profil parent", description = "Récupère les informations du profil parent de l'utilisateur connecté")
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal User user) {
        Optional<ParentProfile> profile = parentProfileService.getProfile(user);
        
        if (profile.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        ParentProfile parentProfile = profile.get();
        UserDto userDto = userMapper.toDto(user);
        
        Map<String, Object> response = Map.of(
            "user", userDto,
            "profile", Map.of(
                "id", parentProfile.getId(),
                "firstName", parentProfile.getFirstName(),
                "lastName", parentProfile.getLastName(),
                "phone", parentProfile.getPhone() != null ? parentProfile.getPhone() : "",
                "relationshipWithStudent", parentProfile.getRelationshipWithStudent(),
                "preferredLanguage", parentProfile.getPreferredLanguage(),
                "address", parentProfile.getAddress() != null ? parentProfile.getAddress() : "",
                "profession", parentProfile.getProfession() != null ? parentProfile.getProfession() : "",
                "isActive", parentProfile.getIsActive()
            )
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Met à jour le profil parent de l'utilisateur connecté.
     *
     * @param user L'utilisateur parent connecté
     * @param request Les nouvelles informations du profil
     * @return Le profil mis à jour
     */
    @PutMapping
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Mettre à jour mon profil parent", description = "Met à jour les informations du profil parent")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateParentProfileRequest request) {
        
        Optional<ParentProfile> profileOpt = parentProfileService.getProfile(user);
        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        ParentProfile profile = profileOpt.get();
        
        // Mettre à jour les champs
        if (request.firstName() != null) {
            profile.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            profile.setLastName(request.lastName());
        }
        if (request.phone() != null) {
            profile.setPhone(request.phone());
        }
        if (request.preferredLanguage() != null) {
            profile.setPreferredLanguage(request.preferredLanguage());
        }
        if (request.address() != null) {
            profile.setAddress(request.address());
        }
        if (request.profession() != null) {
            profile.setProfession(request.profession());
        }
        
        ParentProfile updatedProfile = parentProfileService.updateProfile(profile);
        
        Map<String, Object> response = Map.of(
            "message", "Profil mis à jour avec succès",
            "profile", Map.of(
                "id", updatedProfile.getId(),
                "firstName", updatedProfile.getFirstName(),
                "lastName", updatedProfile.getLastName(),
                "phone", updatedProfile.getPhone() != null ? updatedProfile.getPhone() : "",
                "relationshipWithStudent", updatedProfile.getRelationshipWithStudent(),
                "preferredLanguage", updatedProfile.getPreferredLanguage(),
                "address", updatedProfile.getAddress() != null ? updatedProfile.getAddress() : "",
                "profession", updatedProfile.getProfession() != null ? updatedProfile.getProfession() : "",
                "isActive", updatedProfile.getIsActive()
            )
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * DTO pour la mise à jour du profil parent.
     */
    public record UpdateParentProfileRequest(
            String firstName,
            String lastName,
            String phone,
            String preferredLanguage,
            String address,
            String profession
    ) {}
}
