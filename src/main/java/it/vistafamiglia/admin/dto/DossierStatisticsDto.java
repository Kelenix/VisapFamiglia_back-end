package it.vistafamiglia.admin.dto;

/**
 * DTO typé pour les statistiques de dossiers.
 * Remplace le cast non sécurisé {@code (Map<String, Long>) globalStats.get("dossiers")}.
 */
public record DossierStatisticsDto(
        long total,
        long submitted,
        long inReview,
        long approved,
        long rejected,
        long draft
) {}
