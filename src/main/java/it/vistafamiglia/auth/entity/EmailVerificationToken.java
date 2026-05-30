package it.vistafamiglia.auth.entity;

import it.vistafamiglia.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Token de vérification d'email envoyé à l'utilisateur après l'inscription.
 *
 * <p>Le token est généré aléatoirement (UUID), envoyé par email, et expire au bout de 24h.
 * Une fois consommé, il est marqué `used=true` et ne peut plus être réutilisé.</p>
 */
@Entity
@Table(name = "email_verification_tokens")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class EmailVerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    @Builder.Default
    private boolean used = false;
}
