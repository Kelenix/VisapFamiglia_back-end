package it.vistafamiglia.student.mapper;

import it.vistafamiglia.student.dto.StudentProfileDto;
import it.vistafamiglia.student.entity.StudentProfile;
import org.mapstruct.Mapper;

/**
 * Mapper pour convertir entre les entités {@link StudentProfile} et les DTOs {@link StudentProfileDto}.
 *
 * <p>Cette interface utilise MapStruct pour générer automatiquement le code de mapping
 * entre les objets de domaine et les objets de transfert de données. MapStruct génère
 * une implémentation concrète au moment de la compilation, offrant des performances
 * optimales sans réflexion.</p>
 *
 * <p>Le mapper gère les conversions complexes comme le calcul du statut mineur
 * via des expressions personnalisées.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see StudentProfile
 * @see StudentProfileDto
 */
@Mapper(componentModel = "spring")
public interface StudentProfileMapper {

    /**
     * Convertit une entité {@link StudentProfile} en DTO {@link StudentProfileDto}.
     *
     * <p>Cette méthode mappe tous les champs de base de l'entité vers le DTO.
     * Le champ {@code minor} est calculé dynamiquement en appelant la méthode
     * {@link StudentProfile#isMinor()} de l'entité source.</p>
     *
     * <p>Le mapping utilise une expression personnalisée pour le calcul du statut mineur,
     * garantissant que la logique métier reste centralisée dans l'entité de domaine.</p>
     *
     * @param entity L'entité {@link StudentProfile} à convertir
     * @return Le DTO {@link StudentProfileDto} correspondant
     */
    default StudentProfileDto toDto(StudentProfile entity) {
        if (entity == null) return null;
        var user = entity.getUser();
        String email = user != null ? user.getEmail() : null;

        return new StudentProfileDto(
                entity.getId(),
                email,
                entity.getFirstName(),
                entity.getLastName(),
                entity.getBirthDate(),
                entity.getBirthCountry(),
                entity.getVisaSubmissionCountry(),
                entity.isMinor(),
                entity.getCurrentStudyLevel(),
                entity.getPreferredLanguage(),
                entity.getLanguageLevel(),
                entity.getPhone(),
                entity.getAddress(),
                entity.getCity(),
                entity.getCountryOfResidence()
        );
    }
}

