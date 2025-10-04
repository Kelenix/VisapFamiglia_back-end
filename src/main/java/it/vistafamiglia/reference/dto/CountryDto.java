package it.vistafamiglia.reference.dto;


/**
 * DTO pour les informations de pays.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
public record CountryDto(
        Long id,
        String code,
        String name,
        String region
) {}
