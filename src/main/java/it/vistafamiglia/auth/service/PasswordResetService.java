package it.vistafamiglia.auth.service;

import it.vistafamiglia.auth.entity.PasswordResetToken;
import it.vistafamiglia.auth.repository.PasswordResetTokenRepository;
import it.vistafamiglia.configuration.EmailService;
import it.vistafamiglia.securite.PasswordValidator;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    /**
     * Crée un token de réinitialisation et envoie l'email.
     * Retourne toujours sans révéler si l'email existe (anti-énumération).
     */
    @Transactional
    public void requestPasswordReset(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            log.debug("Demande de reset pour email inexistant (ignorée silencieusement) : {}", email);
            return;
        }
        User user = userOpt.get();
        String rawToken = UUID.randomUUID().toString();
        PasswordResetToken token = PasswordResetToken.builder()
                .token(rawToken)
                .user(user)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .used(false)
                .build();
        tokenRepository.save(token);
        emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), rawToken);
        log.info("Token de reset créé pour l'utilisateur : {}", user.getEmail());
    }

    /**
     * Valide le token et met à jour le mot de passe.
     * @throws IllegalArgumentException si le token est invalide, expiré ou déjà utilisé.
     */
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken token = tokenRepository.findByToken(rawToken)
                .orElseThrow(() -> new IllegalArgumentException("Lien de réinitialisation invalide ou expiré."));

        if (token.isUsed()) {
            throw new IllegalArgumentException("Ce lien a déjà été utilisé.");
        }
        if (Instant.now().isAfter(token.getExpiresAt())) {
            throw new IllegalArgumentException("Le lien de réinitialisation a expiré. Veuillez en demander un nouveau.");
        }

        PasswordValidator.validate(newPassword);
        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);
        log.info("Mot de passe réinitialisé pour : {}", user.getEmail());
    }

    /** Nettoyage automatique des tokens expirés et utilisés toutes les heures. */
    @Scheduled(fixedDelay = 3_600_000)
    @Transactional
    public void cleanUpExpiredTokens() {
        tokenRepository.deleteExpiredAndUsed(Instant.now());
        log.debug("Nettoyage des tokens de reset expirés effectué.");
    }
}
