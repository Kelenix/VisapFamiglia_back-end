package it.vistafamiglia.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gère les connexions SSE (Server-Sent Events) par utilisateur.
 * Permet de pousser des notifications en temps réel sans WebSocket.
 * Compatible avec le cookie httpOnly et le proxy Angular.
 */
@Service
@Slf4j
public class SseNotificationService {

    /** Un émetteur SSE par utilisateur connecté (userId → SseEmitter). */
    private final ConcurrentHashMap<UUID, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * Ouvre une connexion SSE pour l'utilisateur donné.
     * Ferme l'ancienne connexion s'il en avait déjà une (onglet rechargé).
     */
    public SseEmitter subscribe(UUID userId) {
        // Fermer une éventuelle connexion précédente
        SseEmitter old = emitters.remove(userId);
        if (old != null) { try { old.complete(); } catch (Exception ignored) {} }

        SseEmitter emitter = new SseEmitter(0L); // pas de timeout serveur

        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId));
        emitter.onTimeout(()     -> emitters.remove(userId));
        emitter.onError(e        -> emitters.remove(userId));

        // Signal de connexion établie
        try {
            emitter.send(SseEmitter.event().name("connected").data("OK"));
        } catch (IOException e) {
            emitters.remove(userId);
        }

        log.debug("SSE connecté pour l'utilisateur {} ({} connexions actives)", userId, emitters.size());
        return emitter;
    }

    /**
     * Envoie une notification en temps réel à un utilisateur spécifique.
     * Appelé par NotificationService après chaque createNotification().
     */
    public void push(UUID userId, Map<String, Object> payload) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter == null) return; // utilisateur non connecté, pas de problème

        try {
            emitter.send(SseEmitter.event().name("notification").data(payload));
            log.debug("SSE notification envoyée à l'utilisateur {}", userId);
        } catch (IOException e) {
            emitters.remove(userId);
            log.debug("SSE connexion fermée pour l'utilisateur {} (client déconnecté)", userId);
        }
    }

    /** Heartbeat toutes les 25 secondes pour garder les connexions vivantes. */
    @Scheduled(fixedDelay = 25_000)
    public void heartbeat() {
        emitters.forEach((userId, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name("heartbeat").data("ping"));
            } catch (Exception e) {
                emitters.remove(userId);
            }
        });
    }

    public int activeConnections() { return emitters.size(); }
}
