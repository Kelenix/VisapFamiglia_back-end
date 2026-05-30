package it.vistafamiglia.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Préférences utilisateur (notifications, thème, langue).
 *
 * <p>Entité séparée de {@link User} pour rester additive et non-intrusive.
 * Liée à l'utilisateur par son identifiant ({@code userId}), créée à la volée
 * avec des valeurs par défaut lors du premier accès.</p>
 *
 * @author VisApp Team
 * @since 2025
 */
@Entity
@Table(name = "user_preferences", uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_preferences_user", columnNames = "user_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /** Identifiant de l'utilisateur propriétaire de ces préférences. */
    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    /** Recevoir les notifications par email. */
    @Builder.Default
    @Column(name = "email_notifications", nullable = false)
    private boolean emailNotifications = true;

    /** Recevoir les notifications par SMS. */
    @Builder.Default
    @Column(name = "sms_notifications", nullable = false)
    private boolean smsNotifications = false;

    /** Recevoir les notifications push (in-app). */
    @Builder.Default
    @Column(name = "push_notifications", nullable = false)
    private boolean pushNotifications = true;

    /** Thème de l'interface : "light" ou "dark". */
    @Builder.Default
    @Column(name = "theme", length = 20, nullable = false)
    private String theme = "light";

    /** Langue préférée de l'interface (code ISO : fr, en, it). */
    @Builder.Default
    @Column(name = "language", length = 10, nullable = false)
    private String language = "fr";

    @Builder.Default
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Builder.Default
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
}
