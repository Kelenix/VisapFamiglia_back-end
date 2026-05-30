package it.vistafamiglia.securite;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiter par IP pour les endpoints de login.
 * Limite : 5 tentatives par minute par adresse IP.
 * Un nettoyage planifié supprime les buckets inactifs toutes les heures.
 */
@Service
@Slf4j
public class LoginRateLimiterService {

    private static final int MAX_ATTEMPTS  = 5;
    private static final Duration WINDOW   = Duration.ofMinutes(1);

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket newBucket() {
        // bucket4j 8.x : Bandwidth.builder() remplace Bandwidth.classic() + Refill.intervally().
        // Comportement identique : MAX_ATTEMPTS jetons, recharge complète toutes les WINDOW.
        Bandwidth limit = Bandwidth.builder()
                .capacity(MAX_ATTEMPTS)
                .refillIntervally(MAX_ATTEMPTS, WINDOW)
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    /**
     * Tente de consommer un jeton pour l'IP donnée.
     * @return true si la tentative est autorisée, false si la limite est atteinte.
     */
    public boolean tryConsume(String ip) {
        Bucket bucket = buckets.computeIfAbsent(ip, k -> newBucket());
        boolean allowed = bucket.tryConsume(1);
        if (!allowed) {
            log.warn("Rate limit dépassé pour l'IP : {}", ip);
        }
        return allowed;
    }

    /**
     * Estime le nombre de secondes à attendre avant la prochaine tentative autorisée.
     */
    public long getRetryAfterSeconds(String ip) {
        Bucket bucket = buckets.get(ip);
        if (bucket == null) return WINDOW.getSeconds();
        long nanosToWait = bucket.estimateAbilityToConsume(1).getNanosToWaitForRefill();
        return Math.max(1, nanosToWait / 1_000_000_000L);
    }

    /** Supprime les buckets pleins (non limités) toutes les heures pour éviter les fuites mémoire. */
    @Scheduled(fixedDelay = 3_600_000)
    public void cleanUp() {
        buckets.entrySet().removeIf(e -> e.getValue().getAvailableTokens() == MAX_ATTEMPTS);
        log.debug("Nettoyage des buckets de rate limiting — {} entrées actives", buckets.size());
    }
}
