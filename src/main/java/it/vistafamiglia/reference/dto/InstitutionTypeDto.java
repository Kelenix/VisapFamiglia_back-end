package it.vistafamiglia.reference.dto;


/**
 * DTO pour les informations de types d'institutions.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
public record InstitutionTypeDto(
        Long id,
        String code,
        String name,
        String description
) {}
