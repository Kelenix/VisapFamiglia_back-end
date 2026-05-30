package it.vistafamiglia.admin.dto;

/**
 * DTO typé pour les statistiques utilisateurs par rôle.
 * Remplace le cast non sécurisé {@code (Map<String, Long>) globalStats.get("users")}.
 */
public record UserStatisticsDto(
        long total,
        long students,
        long parents,
        long guarantors,
        long agents,
        long admins
) {}
