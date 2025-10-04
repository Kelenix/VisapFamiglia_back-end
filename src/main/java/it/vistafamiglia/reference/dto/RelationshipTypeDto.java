package it.vistafamiglia.reference.dto;


/**
 * DTO pour les informations de types de relations.
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 */
public record RelationshipTypeDto(
        Long id,
        String code,
        String name,
        String description,
        String category
) {}
