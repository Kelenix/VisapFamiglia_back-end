package it.vistafamiglia.user.service;

import it.vistafamiglia.user.dto.UserPreferencesDto;
import it.vistafamiglia.user.entity.UserPreferences;
import it.vistafamiglia.user.repository.UserPreferencesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Service de gestion des préférences utilisateur.
 *
 * <p>Crée les préférences à la volée avec des valeurs par défaut lors du premier accès,
 * de sorte que les utilisateurs existants n'ont pas besoin de migration.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserPreferencesService {

    private final UserPreferencesRepository repository;

    private static final Set<String> ALLOWED_THEMES = Set.of("light", "dark");
    private static final Set<String> ALLOWED_LANGUAGES = Set.of("fr", "en", "it");

    /**
     * Récupère les préférences de l'utilisateur, en les créant avec les valeurs
     * par défaut si elles n'existent pas encore.
     */
    @Transactional
    public UserPreferences getOrCreate(UUID userId) {
        return repository.findByUserId(userId)
                .orElseGet(() -> {
                    UserPreferences prefs = UserPreferences.builder()
                            .userId(userId)
                            .build();
                    log.debug("Création des préférences par défaut pour userId={}", userId);
                    return repository.save(prefs);
                });
    }

    /**
     * Met à jour partiellement les préférences de l'utilisateur.
     * Seuls les champs non-null du DTO sont appliqués.
     */
    @Transactional
    public UserPreferences update(UUID userId, UserPreferencesDto dto) {
        UserPreferences prefs = getOrCreate(userId);

        if (dto.emailNotifications() != null) prefs.setEmailNotifications(dto.emailNotifications());
        if (dto.smsNotifications() != null)   prefs.setSmsNotifications(dto.smsNotifications());
        if (dto.pushNotifications() != null)  prefs.setPushNotifications(dto.pushNotifications());

        if (dto.theme() != null) {
            String theme = dto.theme().trim().toLowerCase();
            if (!ALLOWED_THEMES.contains(theme)) {
                throw new IllegalArgumentException("Thème invalide. Valeurs autorisées : light, dark");
            }
            prefs.setTheme(theme);
        }

        if (dto.language() != null) {
            String lang = dto.language().trim().toLowerCase();
            if (!ALLOWED_LANGUAGES.contains(lang)) {
                throw new IllegalArgumentException("Langue invalide. Valeurs autorisées : fr, en, it");
            }
            prefs.setLanguage(lang);
        }

        prefs.setUpdatedAt(Instant.now());
        return repository.save(prefs);
    }

    /** Convertit une entité en DTO. */
    public UserPreferencesDto toDto(UserPreferences prefs) {
        return new UserPreferencesDto(
                prefs.isEmailNotifications(),
                prefs.isSmsNotifications(),
                prefs.isPushNotifications(),
                prefs.getTheme(),
                prefs.getLanguage()
        );
    }
}
