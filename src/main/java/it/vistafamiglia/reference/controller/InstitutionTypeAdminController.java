package it.vistafamiglia.reference.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.reference.dto.InstitutionTypeCreationRequest;
import it.vistafamiglia.reference.dto.InstitutionTypeResponse;
import it.vistafamiglia.reference.dto.InstitutionTypeUpdateRequest;
import it.vistafamiglia.reference.service.InstitutionTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/institution-types")
@RequiredArgsConstructor
@Tag(name = "Institution Type Management", description = "Endpoints pour la gestion des types d'institutions par les administrateurs")
public class InstitutionTypeAdminController {

    private final InstitutionTypeService institutionTypeService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Créer un type d'institution", description = "Crée un nouveau type d'institution avec une image optionnelle. Seuls les administrateurs peuvent créer des types d'institutions.")
    public ResponseEntity<?> createInstitutionType(
            @RequestPart("code") String code,
            @RequestPart("name") String name,
            @RequestPart(value = "description", required = false) String description,
            @RequestPart(value = "websiteUrl", required = false) String websiteUrl,
            @RequestPart(value = "displayOrder", required = false) String displayOrderStr,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {
        try {
            InstitutionTypeCreationRequest request = new InstitutionTypeCreationRequest();
            request.setCode(code);
            request.setName(name);
            request.setDescription(description);
            request.setWebsiteUrl(websiteUrl);
            if (displayOrderStr != null && !displayOrderStr.isEmpty()) {
                try {
                    request.setDisplayOrder(Integer.parseInt(displayOrderStr));
                } catch (NumberFormatException e) {
                    request.setDisplayOrder(0);
                }
            }

            InstitutionTypeResponse response = institutionTypeService.createInstitutionType(request, imageFile);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'upload de l'image"));
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Récupérer tous les types d'institutions", description = "Retourne la liste de tous les types d'institutions (actifs et inactifs)")
    public ResponseEntity<List<InstitutionTypeResponse>> getAllInstitutionTypes() {
        List<InstitutionTypeResponse> institutionTypes = institutionTypeService.getAllInstitutionTypes();
        return ResponseEntity.ok(institutionTypes);
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Récupérer les types d'institutions actifs", description = "Retourne uniquement les types d'institutions actifs")
    public ResponseEntity<List<InstitutionTypeResponse>> getActiveInstitutionTypes() {
        List<InstitutionTypeResponse> institutionTypes = institutionTypeService.getActiveInstitutionTypes();
        return ResponseEntity.ok(institutionTypes);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Récupérer un type d'institution par ID", description = "Retourne les détails d'un type d'institution spécifique")
    public ResponseEntity<InstitutionTypeResponse> getInstitutionTypeById(@PathVariable Long id) {
        try {
            InstitutionTypeResponse institutionType = institutionTypeService.getInstitutionTypeById(id);
            return ResponseEntity.ok(institutionType);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Modifier un type d'institution", description = "Met à jour un type d'institution existant avec une image optionnelle. Seuls les administrateurs peuvent modifier des types d'institutions.")
    public ResponseEntity<?> updateInstitutionType(
            @PathVariable Long id,
            @RequestPart(value = "code", required = false) String code,
            @RequestPart(value = "name", required = false) String name,
            @RequestPart(value = "description", required = false) String description,
            @RequestPart(value = "websiteUrl", required = false) String websiteUrl,
            @RequestPart(value = "displayOrder", required = false) String displayOrderStr,
            @RequestPart(value = "active", required = false) String activeStr,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) {
        try {
            InstitutionTypeUpdateRequest request = new InstitutionTypeUpdateRequest();
            request.setCode(code);
            request.setName(name);
            request.setDescription(description);
            request.setWebsiteUrl(websiteUrl);
            if (displayOrderStr != null && !displayOrderStr.isEmpty()) {
                try {
                    request.setDisplayOrder(Integer.parseInt(displayOrderStr));
                } catch (NumberFormatException e) {
                    // Ignorer si la conversion échoue
                }
            }
            if (activeStr != null && !activeStr.isEmpty()) {
                request.setActive(Boolean.parseBoolean(activeStr));
            }

            InstitutionTypeResponse response = institutionTypeService.updateInstitutionType(id, request, imageFile);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'upload de l'image"));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Supprimer un type d'institution", description = "Supprime un type d'institution et son image associée. Seuls les administrateurs peuvent supprimer des types d'institutions.")
    public ResponseEntity<?> deleteInstitutionType(@PathVariable Long id) {
        try {
            institutionTypeService.deleteInstitutionType(id);
            return ResponseEntity.ok(Map.of("message", "Type d'institution supprimé avec succès"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/images/{filename:.+}")
    @Operation(summary = "Récupérer une image de type d'institution", description = "Retourne l'image d'un type d'institution")
    public ResponseEntity<Resource> getInstitutionTypeImage(@PathVariable String filename) {
        try {
            Path imagePath = Paths.get("uploads/institution-types").resolve(filename).normalize();
            Resource resource = new FileSystemResource(imagePath.toFile());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(imagePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

