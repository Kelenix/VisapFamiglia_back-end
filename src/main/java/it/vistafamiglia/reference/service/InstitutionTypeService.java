package it.vistafamiglia.reference.service;

import it.vistafamiglia.reference.dto.InstitutionTypeCreationRequest;
import it.vistafamiglia.reference.dto.InstitutionTypeResponse;
import it.vistafamiglia.reference.dto.InstitutionTypeUpdateRequest;
import it.vistafamiglia.reference.entity.InstitutionType;
import it.vistafamiglia.reference.repository.InstitutionTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InstitutionTypeService {

    private final InstitutionTypeRepository repository;

    @Value("${app.upload.path:uploads}")
    private String uploadBasePath;

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    @Transactional
    public InstitutionTypeResponse createInstitutionType(
            InstitutionTypeCreationRequest request,
            MultipartFile imageFile) throws IOException {

        if (repository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Un type d'institution avec le code '" + request.getCode() + "' existe déjà");
        }

        String imageUrl = saveImage(imageFile);

        InstitutionType entity = InstitutionType.builder()
                .code(request.getCode().toUpperCase().trim())
                .name(request.getName().trim())
                .description(request.getDescription())
                .websiteUrl(request.getWebsiteUrl())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .imageUrl(imageUrl)
                .active(true)
                .build();

        InstitutionType saved = repository.save(entity);
        log.info("Type d'institution créé : {} ({})", saved.getName(), saved.getCode());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InstitutionTypeResponse> getAllInstitutionTypes() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InstitutionTypeResponse> getActiveInstitutionTypes() {
        return repository.findAllActiveOrderByDisplayOrder().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InstitutionTypeResponse getInstitutionTypeById(Long id) {
        InstitutionType entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type d'institution non trouvé avec l'ID : " + id));
        return toResponse(entity);
    }

    @Transactional
    public InstitutionTypeResponse updateInstitutionType(
            Long id,
            InstitutionTypeUpdateRequest request,
            MultipartFile imageFile) throws IOException {

        InstitutionType entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type d'institution non trouvé avec l'ID : " + id));

        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().toUpperCase().trim();
            if (!newCode.equals(entity.getCode()) && repository.existsByCode(newCode)) {
                throw new IllegalArgumentException("Un type d'institution avec le code '" + newCode + "' existe déjà");
            }
            entity.setCode(newCode);
        }
        if (request.getName() != null && !request.getName().isBlank()) {
            entity.setName(request.getName().trim());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getWebsiteUrl() != null) {
            entity.setWebsiteUrl(request.getWebsiteUrl());
        }
        if (request.getDisplayOrder() != null) {
            entity.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getActive() != null) {
            entity.setActive(request.getActive());
        }
        if (imageFile != null && !imageFile.isEmpty()) {
            deleteImage(entity.getImageUrl());
            entity.setImageUrl(saveImage(imageFile));
        }

        InstitutionType saved = repository.save(entity);
        log.info("Type d'institution mis à jour : {} ({})", saved.getName(), saved.getCode());
        return toResponse(saved);
    }

    @Transactional
    public void deleteInstitutionType(Long id) {
        InstitutionType entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type d'institution non trouvé avec l'ID : " + id));
        deleteImage(entity.getImageUrl());
        repository.delete(entity);
        log.info("Type d'institution supprimé : {} ({})", entity.getName(), entity.getCode());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private String saveImage(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) return null;

        String contentType = imageFile.getContentType();
        if (contentType == null || !(contentType.startsWith("image/"))) {
            throw new IllegalArgumentException("Seules les images sont acceptées (JPEG, PNG, GIF, WebP)");
        }
        if (imageFile.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("L'image ne doit pas dépasser 5 MB");
        }

        Path dir = Path.of(uploadBasePath, "institution-types");
        Files.createDirectories(dir);

        String originalFilename = imageFile.getOriginalFilename() != null
                ? imageFile.getOriginalFilename() : "image";
        String extension = "";
        int dot = originalFilename.lastIndexOf('.');
        if (dot > 0) extension = originalFilename.substring(dot);

        String filename = UUID.randomUUID() + extension;
        Files.write(dir.resolve(filename), imageFile.getBytes());
        return filename;
    }

    private void deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) return;
        try {
            Path file = Path.of(uploadBasePath, "institution-types", imageUrl);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("Impossible de supprimer l'image '{}' : {}", imageUrl, e.getMessage());
        }
    }

    private InstitutionTypeResponse toResponse(InstitutionType entity) {
        return InstitutionTypeResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .imageUrl(entity.getImageUrl())
                .websiteUrl(entity.getWebsiteUrl())
                .active(entity.getActive())
                .displayOrder(entity.getDisplayOrder())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
