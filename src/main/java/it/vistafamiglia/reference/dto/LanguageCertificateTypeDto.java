package it.vistafamiglia.reference.dto;


/**
 * DTO pour les informations de types de certificats de langue.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
public record LanguageCertificateTypeDto(
        Long id,
        String code,
        String name,
        String language,
        String description,
        String availableLevels
) {}
