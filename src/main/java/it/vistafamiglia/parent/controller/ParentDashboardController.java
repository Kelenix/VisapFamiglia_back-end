package it.vistafamiglia.parent.controller;

import it.vistafamiglia.parent.entity.ParentLink;
import it.vistafamiglia.parent.service.ParentLinkService;
import it.vistafamiglia.parent.service.ParentProfileService;
import it.vistafamiglia.parent.entity.ParentProfile;
import it.vistafamiglia.dossier.entity.VisaDossier;
import it.vistafamiglia.dossier.repository.VisaDossierRepository;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Contrôleur pour le tableau de bord parent.
 *
 * <p>Ce contrôleur gère toutes les opérations du tableau de bord parent :
 * - Récupération des informations du parent
 * - Récupération des enfants liés
 * - Récupération des dossiers des enfants</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/parent")
@RequiredArgsConstructor
@Tag(name = "Parent Dashboard", description = "Tableau de bord parent")
public class ParentDashboardController {

    private final ParentProfileService parentProfileService;
    private final ParentLinkService parentLinkService;
    private final VisaDossierRepository visaDossierRepository;
    private final UserMapper userMapper;

    /**
     * Récupère le tableau de bord complet du parent.
     *
     * @param user L'utilisateur parent connecté
     * @return Le tableau de bord avec toutes les informations
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Récupérer le tableau de bord parent", description = "Récupère toutes les informations du tableau de bord parent")
    public ResponseEntity<Map<String, Object>> getDashboard(@AuthenticationPrincipal User user) {
        // Récupérer le profil parent
        Optional<ParentProfile> profileOpt = parentProfileService.getProfile(user);
        if (profileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        ParentProfile profile = profileOpt.get();
        UserDto userDto = userMapper.toDto(user);
        
        // Récupérer les enfants liés
        List<ParentLink> links = parentLinkService.listForParent(user);
        
        // Construire la réponse
        Map<String, Object> response = new java.util.HashMap<>();
        
        Map<String, Object> parentInfo = new java.util.HashMap<>();
        parentInfo.put("id", user.getId());
        parentInfo.put("firstName", profile.getFirstName());
        parentInfo.put("lastName", profile.getLastName());
        parentInfo.put("email", user.getEmail());
        parentInfo.put("phone", profile.getPhone() != null ? profile.getPhone() : "");
        response.put("parentInfo", parentInfo);
        
        List<Map<String, Object>> children = links.stream().map(link -> {
            User child = link.getChild();
            List<VisaDossier> dossiers = visaDossierRepository.findByOwner(child);
            
            Map<String, Object> childMap = new java.util.HashMap<>();
            childMap.put("id", child.getId());
            childMap.put("firstName", child.getFirstName());
            childMap.put("lastName", child.getLastName());
            childMap.put("email", child.getEmail());
            childMap.put("linkStatus", link.getStatus().name());
            
            List<Map<String, Object>> dossiersList = dossiers.stream().map(dossier -> {
                Map<String, Object> dossierMap = new java.util.HashMap<>();
                dossierMap.put("id", dossier.getId());
                dossierMap.put("dossierNumber", dossier.getDossierNumber());
                dossierMap.put("status", dossier.getDossierStatus().name());
                dossierMap.put("visaCountry", dossier.getVisaCountry());
                dossierMap.put("createdAt", dossier.getCreatedAt().toString());
                return dossierMap;
            }).collect(Collectors.toList());
            
            childMap.put("dossiers", dossiersList);
            return childMap;
        }).collect(Collectors.toList());
        
        response.put("children", children);
        response.put("notifications", List.of()); // TODO: Implémenter les notifications
        
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les enfants liés avec leurs dossiers.
     *
     * @param user L'utilisateur parent connecté
     * @return Liste des enfants liés
     */
    @GetMapping("/children")
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Récupérer les enfants liés", description = "Récupère tous les enfants liés au parent")
    public ResponseEntity<List<Map<String, Object>>> getChildren(@AuthenticationPrincipal User user) {
        List<ParentLink> links = parentLinkService.listForParent(user);
        
        List<Map<String, Object>> children = links.stream().map(link -> {
            User child = link.getChild();
            List<VisaDossier> dossiers = visaDossierRepository.findByOwner(child);
            
            Map<String, Object> childMap = new java.util.HashMap<>();
            childMap.put("id", child.getId());
            childMap.put("firstName", child.getFirstName());
            childMap.put("lastName", child.getLastName());
            childMap.put("email", child.getEmail());
            childMap.put("linkStatus", link.getStatus().name());
            
            List<Map<String, Object>> dossiersList = dossiers.stream().map(dossier -> {
                Map<String, Object> dossierMap = new java.util.HashMap<>();
                dossierMap.put("id", dossier.getId());
                dossierMap.put("dossierNumber", dossier.getDossierNumber());
                dossierMap.put("status", dossier.getDossierStatus().name());
                dossierMap.put("visaCountry", dossier.getVisaCountry());
                dossierMap.put("createdAt", dossier.getCreatedAt().toString());
                return dossierMap;
            }).collect(Collectors.toList());
            
            childMap.put("dossiers", dossiersList);
            return childMap;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(children);
    }

    /**
     * Récupère les dossiers d'un enfant spécifique.
     *
     * @param user L'utilisateur parent connecté
     * @param childId L'ID de l'enfant
     * @return Liste des dossiers de l'enfant
     */
    @GetMapping("/children/{childId}/dossiers")
    @PreAuthorize("hasRole('ROLE_PARENT')")
    @Operation(summary = "Récupérer les dossiers d'un enfant", description = "Récupère tous les dossiers d'un enfant spécifique")
    public ResponseEntity<List<Map<String, Object>>> getChildDossiers(
            @AuthenticationPrincipal User user,
            @PathVariable Long childId) {
        
        // Vérifier que l'enfant est lié au parent
        List<ParentLink> links = parentLinkService.listForParent(user);
        boolean isLinked = links.stream()
            .anyMatch(link -> link.getChild().getId().equals(childId));
        
        if (!isLinked) {
            return ResponseEntity.status(403).build();
        }
        
        // Récupérer les dossiers de l'enfant
        User child = new User();
        child.setId(childId);
        List<VisaDossier> dossiers = visaDossierRepository.findByOwner(child);
        
        List<Map<String, Object>> dossiersResponse = dossiers.stream().map(dossier -> {
            Map<String, Object> dossierMap = new java.util.HashMap<>();
            dossierMap.put("id", dossier.getId());
            dossierMap.put("dossierNumber", dossier.getDossierNumber());
            dossierMap.put("status", dossier.getDossierStatus().name());
            dossierMap.put("visaCountry", dossier.getVisaCountry());
            dossierMap.put("createdAt", dossier.getCreatedAt().toString());
            dossierMap.put("submittedAt", dossier.getSubmittedAt() != null ? dossier.getSubmittedAt().toString() : null);
            return dossierMap;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(dossiersResponse);
    }
}
