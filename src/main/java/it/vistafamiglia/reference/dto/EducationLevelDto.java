package it.vistafamiglia.reference.dto;


/**
 * DTO pour les informations de niveaux d'éducation.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
public record EducationLevelDto(
        Long id,
        String code,
        String name,
        String description,
        Integer levelOrder
) {}
