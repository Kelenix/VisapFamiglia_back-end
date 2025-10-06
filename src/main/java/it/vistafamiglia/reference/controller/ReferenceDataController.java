package it.vistafamiglia.reference.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.reference.dto.*;
import it.vistafamiglia.reference.entity.*;
import it.vistafamiglia.reference.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour les données de référence du système VisApp Famiglia.
 *
 * <p>Ce contrôleur expose les endpoints permettant de récupérer toutes les données
 * de référence utilisées dans les formulaires et listes déroulantes de l'application.
 * Il fournit un accès centralisé et cohérent à ces données.</p>
 *
 * <p>Les données de référence incluent :
 * <ul>
 *   <li>Pays du monde</li>
 *   <li>Types de certificats de langue</li>
 *   <li>Niveaux d'éducation</li>
 *   <li>Types de relations</li>
 *   <li>Types d'institutions</li>
 *   <li>Types de départements</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
@RestController
@RequestMapping("/api/reference")
@RequiredArgsConstructor
@Tag(name = "Reference Data", description = "Endpoints pour les données de référence (pays, certificats, niveaux, etc.)")
public class ReferenceDataController {

    private final CountryRepository countryRepository;
    private final LanguageCertificateTypeRepository languageCertificateTypeRepository;
    private final EducationLevelRepository educationLevelRepository;
    private final RelationshipTypeRepository relationshipTypeRepository;
    private final InstitutionTypeRepository institutionTypeRepository;
    private final DepartmentTypeRepository departmentTypeRepository;

    /**
     * Récupère tous les pays actifs.
     *
     * @return Liste de tous les pays actifs triés par ordre d'affichage
     */
    @GetMapping("/countries")
    @Operation(summary = "Lister tous les pays", description = "Retourne tous les pays actifs triés par ordre d'affichage")
    public ResponseEntity<List<CountryDto>> getCountries() {
        List<Country> countries = countryRepository.findAllActiveOrderByDisplayOrder();
        List<CountryDto> countryDtos = countries.stream()
                .map(country -> new CountryDto(
                        country.getId(),
                        country.getCode(),
                        country.getName(),
                        country.getRegion()
                ))
                .toList();
        return ResponseEntity.ok(countryDtos);
    }

    /**
     * Récupère tous les pays d'une région spécifique.
     *
     * @param region La région pour laquelle récupérer les pays
     * @return Liste des pays actifs de la région spécifiée
     */
    @GetMapping("/countries/region/{region}")
    @Operation(summary = "Lister les pays par région", description = "Retourne tous les pays actifs d'une région spécifique")
    public ResponseEntity<List<CountryDto>> getCountriesByRegion(@PathVariable String region) {
        List<Country> countries = countryRepository.findByRegionAndActiveTrue(region);
        List<CountryDto> countryDtos = countries.stream()
                .map(country -> new CountryDto(
                        country.getId(),
                        country.getCode(),
                        country.getName(),
                        country.getRegion()
                ))
                .toList();
        return ResponseEntity.ok(countryDtos);
    }

    /**
     * Récupère tous les types de certificats de langue actifs.
     *
     * @return Liste de tous les types de certificats actifs
     */
    @GetMapping("/language-certificates")
    @Operation(summary = "Lister tous les types de certificats de langue", description = "Retourne tous les types de certificats de langue actifs")
    public ResponseEntity<List<LanguageCertificateTypeDto>> getLanguageCertificates() {
        List<LanguageCertificateType> certificates = languageCertificateTypeRepository.findAllActiveOrderByDisplayOrder();
        List<LanguageCertificateTypeDto> certificateDtos = certificates.stream()
                .map(cert -> new LanguageCertificateTypeDto(
                        cert.getId(),
                        cert.getCode(),
                        cert.getName(),
                        cert.getLanguage(),
                        cert.getDescription(),
                        cert.getAvailableLevels()
                ))
                .toList();
        return ResponseEntity.ok(certificateDtos);
    }

    /**
     * Récupère tous les types de certificats de langue pour une langue spécifique.
     *
     * @param language La langue pour laquelle récupérer les certificats
     * @return Liste des types de certificats pour la langue spécifiée
     */
    @GetMapping("/language-certificates/language/{language}")
    @Operation(summary = "Lister les certificats par langue", description = "Retourne tous les types de certificats pour une langue spécifique")
    public ResponseEntity<List<LanguageCertificateTypeDto>> getLanguageCertificatesByLanguage(@PathVariable String language) {
        List<LanguageCertificateType> certificates = languageCertificateTypeRepository.findByLanguageAndActiveTrue(language);
        List<LanguageCertificateTypeDto> certificateDtos = certificates.stream()
                .map(cert -> new LanguageCertificateTypeDto(
                        cert.getId(),
                        cert.getCode(),
                        cert.getName(),
                        cert.getLanguage(),
                        cert.getDescription(),
                        cert.getAvailableLevels()
                ))
                .toList();
        return ResponseEntity.ok(certificateDtos);
    }

    /**
     * Récupère tous les niveaux d'éducation actifs.
     *
     * @return Liste de tous les niveaux d'éducation actifs triés par ordre hiérarchique
     */
    @GetMapping("/education-levels")
    @Operation(summary = "Lister tous les niveaux d'éducation", description = "Retourne tous les niveaux d'éducation actifs triés par ordre hiérarchique")
    public ResponseEntity<List<EducationLevelDto>> getEducationLevels() {
        List<EducationLevel> levels = educationLevelRepository.findAllActiveOrderByLevelOrder();
        List<EducationLevelDto> levelDtos = levels.stream()
                .map(level -> new EducationLevelDto(
                        level.getId(),
                        level.getCode(),
                        level.getName(),
                        level.getDescription(),
                        level.getLevelOrder()
                ))
                .toList();
        return ResponseEntity.ok(levelDtos);
    }

    /**
     * Récupère tous les types de relations actifs.
     *
     * @return Liste de tous les types de relations actifs
     */
    @GetMapping("/relationship-types")
    @Operation(summary = "Lister tous les types de relations", description = "Retourne tous les types de relations actifs")
    public ResponseEntity<List<RelationshipTypeDto>> getRelationshipTypes() {
        List<RelationshipType> relationships = relationshipTypeRepository.findAllActiveOrderByDisplayOrder();
        List<RelationshipTypeDto> relationshipDtos = relationships.stream()
                .map(rel -> new RelationshipTypeDto(
                        rel.getId(),
                        rel.getCode(),
                        rel.getName(),
                        rel.getDescription(),
                        rel.getCategory()
                ))
                .toList();
        return ResponseEntity.ok(relationshipDtos);
    }

    /**
     * Récupère tous les types de relations d'une catégorie spécifique.
     *
     * @param category La catégorie pour laquelle récupérer les types de relations
     * @return Liste des types de relations de la catégorie spécifiée
     */
    @GetMapping("/relationship-types/category/{category}")
    @Operation(summary = "Lister les types de relations par catégorie", description = "Retourne tous les types de relations d'une catégorie spécifique")
    public ResponseEntity<List<RelationshipTypeDto>> getRelationshipTypesByCategory(@PathVariable String category) {
        List<RelationshipType> relationships = relationshipTypeRepository.findByCategoryAndActiveTrue(category);
        List<RelationshipTypeDto> relationshipDtos = relationships.stream()
                .map(rel -> new RelationshipTypeDto(
                        rel.getId(),
                        rel.getCode(),
                        rel.getName(),
                        rel.getDescription(),
                        rel.getCategory()
                ))
                .toList();
        return ResponseEntity.ok(relationshipDtos);
    }

    /**
     * Récupère tous les types d'institutions actifs.
     *
     * @return Liste de tous les types d'institutions actifs
     */
    @GetMapping("/institution-types")
    @Operation(summary = "Lister tous les types d'institutions", description = "Retourne tous les types d'institutions actifs")
    public ResponseEntity<List<InstitutionTypeDto>> getInstitutionTypes() {
        List<InstitutionType> institutions = institutionTypeRepository.findAllActiveOrderByDisplayOrder();
        List<InstitutionTypeDto> institutionDtos = institutions.stream()
                .map(inst -> new InstitutionTypeDto(
                        inst.getId(),
                        inst.getCode(),
                        inst.getName(),
                        inst.getDescription()
                ))
                .toList();
        return ResponseEntity.ok(institutionDtos);
    }

    /**
     * Récupère tous les types de départements actifs.
     *
     * @return Liste de tous les types de départements actifs
     */
    @GetMapping("/department-types")
    @Operation(summary = "Lister tous les types de départements", description = "Retourne tous les types de départements actifs")
    public ResponseEntity<List<DepartmentTypeDto>> getDepartmentTypes() {
        List<DepartmentType> departments = departmentTypeRepository.findAllActiveOrderByDisplayOrder();
        List<DepartmentTypeDto> departmentDtos = departments.stream()
                .map(dept -> new DepartmentTypeDto(
                        dept.getId(),
                        dept.getCode(),
                        dept.getName(),
                        dept.getDescription()
                ))
                .toList();
        return ResponseEntity.ok(departmentDtos);
    }
}
