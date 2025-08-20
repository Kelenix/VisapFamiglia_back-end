package it.vistafamiglia.vistafamilgia.user.mapper;

import it.vistafamiglia.vistafamilgia.user.dto.UserDto;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.mapstruct.Mapper;

/**
 * Interface de mapping entre l'entité User et le DTO UserDto
 *
 * Cette interface utilise MapStruct pour générer automatiquement
 * le code de conversion entre l'entité JPA User et le DTO UserDto.
 *
 * Fonctionnalités :
 * - Conversion automatique User → UserDto
 * - Mapping des champs avec noms identiques
 * - Gestion automatique des types complexes (UUID, Set<RoleName>)
 * - Génération de code optimisé à la compilation
 * - Support des conversions personnalisées si nécessaire
 *
 * Avantages de MapStruct :
 * - Performance optimale (pas de réflexion à l'exécution)
 * - Code généré à la compilation (pas de runtime overhead)
 * - Validation des mappings à la compilation
 * - Support des conversions complexes et imbriquées
 * - Intégration parfaite avec Spring Boot
 *
 * Utilisation :
 * - Dans les services pour convertir les entités en DTOs
 * - Dans les contrôleurs pour la sérialisation JSON
 * - Pour la communication avec le frontend
 * - Pour masquer les détails d'implémentation JPA
 *
 * Configuration :
 * - componentModel = "spring" : Crée un bean Spring injectable
 * - Génération automatique des implémentations
 * - Support des annotations Spring et JPA
 */

@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Convertit une entité User en DTO UserDto
     *
     * Cette méthode mappe automatiquement tous les champs correspondants :
     * - id → id (UUID)
     * - email → email (String)
     * - roles → roles (Set<RoleName>)
     * - preferredLocale → preferredLocale (String)
     * - premiumActive → premiumActive (Boolean)
     * - emailVerified → emailVerified (Boolean)
     *
     * Champs exclus du mapping :
     * - passwordHash (sécurité)
     - firstName et lastName (non présents dans UserDto)
     * - createdAt (non exposé via l'API)
     *
     * @param user L'entité User à convertir
     * @return Le DTO UserDto correspondant
     */
    UserDto toDto(User user);
}
