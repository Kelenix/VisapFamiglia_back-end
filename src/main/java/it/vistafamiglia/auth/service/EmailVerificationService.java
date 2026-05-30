package it.vistafamiglia.auth.service;

import it.vistafamiglia.auth.entity.EmailVerificationToken;
import it.vistafamiglia.auth.repository.EmailVerificationTokenRepository;
import it.vistafamiglia.configuration.EmailService;
import it.vistafamiglia.user.entity.User;
import it.vistafamiglia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

/**
 * Gère la vérification d'adresse email après inscription.
 *
 * <p>Stratégie : avertissement seulement (le login n'est jamais bloqué).
 * - Si SMTP est configuré : un token est généré, l'email est envoyé, l'utilisateur
 *   reste `emailVerified=false` jusqu'à ce qu'il clique sur le lien. Le frontend affiche
 *   un bandeau persistant tant que l'email n'est pas vérifié.
 * - Si SMTP n'est pas configuré (graceful degradation) : l'utilisateur est marqué
 *   `emailVerified=true` immédiatement à l'inscription pour ne pas générer de friction
 *   inutile dans les environnements de dev/staging.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    /**
     * Déclenche la procédure de vérification email pour un nouvel utilisateur.
     * Idempotent — peut être appelé plusieurs fois sans danger.
     */
    @Transactional
    public void requestVerification(User user) {
        if (user == null) return;

        // Si déjà vérifié, ne rien faire
        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            return;
        }

        // Graceful degradation : SMTP indisponible → auto-vérifier
        if (!emailService.isAvailable()) {
            user.setEmailVerified(true);
            userRepository.save(user);
            log.info("SMTP indisponible — email auto-vérifié pour {}", user.getEmail());
            return;
        }

        String rawToken = UUID.randomUUID().toString();
        EmailVerificationToken token = EmailVerificationToken.builder()
                .token(rawToken)
                .user(user)
                .expiresAt(Instant.now().plus(24, ChronoUnit.HOURS))
                .used(false)
                .build();
        tokenRepository.save(token);

        emailService.sendEmailVerification(user.getEmail(), user.getFirstName(), rawToken);
        log.info("Token de vérification email créé pour {}", user.getEmail());
    }

    /**
     * Consomme le token et marque l'email comme vérifié.
     * @throws IllegalArgumentException si le token est invalide, expiré ou déjà utilisé.
     */
    @Transactional
    public void verifyEmail(String rawToken) {
        EmailVerificationToken token = tokenRepository.findByToken(rawToken)
                .orElseThrow(() -> new IllegalArgumentException("Lien de vérification invalide ou expiré."));

        if (token.isUsed()) {
            throw new IllegalArgumentException("Ce lien a déjà été utilisé.");
        }
        if (Instant.now().isAfter(token.getExpiresAt())) {
            throw new IllegalArgumentException("Le lien de vérification a expiré. Veuillez en demander un nouveau.");
        }

        User user = token.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);
        log.info("Email vérifié avec succès pour {}", user.getEmail());
    }

    /**
     * Renvoie un nouvel email de vérification pour l'utilisateur dont l'email est fourni.
     * Anti-énumération : retourne silencieusement si l'email n'existe pas ou est déjà vérifié.
     */
    @Transactional
    public void resendVerification(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            log.debug("Demande de renvoi pour email inexistant (ignorée) : {}", email);
            return;
        }
        User user = userOpt.get();
        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            log.debug("Email déjà vérifié, renvoi ignoré : {}", email);
            return;
        }
        requestVerification(user);
    }

    /** Nettoyage automatique des tokens expirés et utilisés toutes les heures. */
    @Scheduled(fixedDelay = 3_600_000)
    @Transactional
    public void cleanUpExpiredTokens() {
        tokenRepository.deleteExpiredAndUsed(Instant.now());
        log.debug("Nettoyage des tokens de vérification email expirés effectué.");
    }
}
