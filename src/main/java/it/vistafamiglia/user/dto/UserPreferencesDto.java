package it.vistafamiglia.user.dto;

/**
 * DTO pour la lecture et la mise à jour des préférences utilisateur.
 *
 * <p>Tous les champs sont nullable pour permettre des mises à jour partielles :
 * seuls les champs non-null sont appliqués lors d'un PUT.</p>
 */
public record UserPreferencesDto(
        Boolean emailNotifications,
        Boolean smsNotifications,
        Boolean pushNotifications,
        String theme,
        String language
) {
}
