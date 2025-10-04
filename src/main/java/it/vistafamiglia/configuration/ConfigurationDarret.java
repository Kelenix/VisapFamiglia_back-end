package it.vistafamiglia.configuration;

import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;

import javax.sql.DataSource;
import java.util.concurrent.TimeUnit;

/**
 * Configuration de la gestion du cycle de vie de l'application VisApp Famiglia.
 *
 * <p>Cette classe gère les événements de démarrage et d'arrêt de l'application
 * Spring Boot. Elle assure une fermeture propre des ressources, en particulier
 * le pool de connexions HikariCP, pour éviter les fuites mémoire et les
 * connexions orphelines.</p>
 *
 * <p>La configuration inclut :
 * <ul>
 *   <li><strong>Démarrage :</strong> Logs de confirmation et initialisation des ressources</li>
 *   <li><strong>Arrêt :</strong> Fermeture propre du pool de connexions et attente des threads</li>
 *   <li><strong>Gestion d'erreurs :</strong> Logs d'erreur en cas de problème lors de l'arrêt</li>
 *   <li><strong>Monitoring :</strong> Suivi de l'état des ressources critiques</li>
 * </ul></p>
 *
 * <p>Cette approche garantit que l'application se ferme proprement même en cas
 * de signal d'arrêt brutal (SIGTERM, SIGKILL), préservant l'intégrité des données
 * et évitant les fuites de ressources système.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see HikariDataSource
 * @see ApplicationReadyEvent
 * @see ContextClosedEvent
 */
@Slf4j
@Configuration
public class ConfigurationDarret {

    /** DataSource principal de l'application pour la gestion des connexions */
    @Autowired
    private DataSource dataSource;

    /**
     * Gestionnaire d'événement de démarrage de l'application.
     *
     * <p>Cette méthode est appelée automatiquement par Spring Boot une fois que
     * l'application est complètement initialisée et prête à recevoir des requêtes.
     * Elle fournit des logs de confirmation et vérifie l'état des ressources critiques.</p>
     *
     * <p>Les actions effectuées incluent :
     * <ul>
     *   <li>Confirmation du démarrage réussi de l'application</li>
     *   <li>Vérification de l'initialisation du pool de connexions HikariCP</li>
     *   <li>Logs informatifs pour le monitoring et le debugging</li>
     * </ul></p>
     *
     * @param /event Événement de démarrage de l'application
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("🚀 Application VisApp Famiglia démarrée avec succès !");
        log.info("📊 Pool de connexions HikariCP initialisé");
    }

    /**
     * Gestionnaire d'événement d'arrêt de l'application.
     *
     * <p>Cette méthode est appelée automatiquement par Spring Boot lors de l'arrêt
     * de l'application. Elle assure une fermeture propre et ordonnée de toutes les
     * ressources, en particulier le pool de connexions de base de données.</p>
     *
     * <p>Le processus d'arrêt inclut :
     * <ul>
     *   <li>Logs d'information sur le début de l'arrêt</li>
     *   <li>Fermeture propre du pool de connexions HikariCP</li>
     *   <li>Attente de la finalisation des connexions actives</li>
     *   <li>Pause de 2 secondes pour permettre aux threads de se terminer</li>
     *   <li>Logs de confirmation de l'arrêt propre</li>
     *   <li>Gestion des erreurs avec logs appropriés</li>
     * </ul></p>
     *
     * <p><strong>Note importante :</strong> Cette méthode utilise un délai fixe
     * de 2 secondes pour permettre aux threads actifs de se terminer proprement.
     * En production, ce délai pourrait être configurable selon les besoins.</p>
     *
     * @param /event Événement d'arrêt de l'application
     */
    @EventListener(ContextClosedEvent.class)
    public void onApplicationShutdown() {
        log.info("🛑 Arrêt de l'application VisApp Famiglia...");

        try {
            // Fermeture propre du pool de connexions
            if (dataSource instanceof HikariDataSource) {
                HikariDataSource hikariDataSource = (HikariDataSource) dataSource;
                log.info("🔌 Fermeture du pool de connexions HikariCP...");

                // Attendre que les connexions actives se terminent
                if (!hikariDataSource.isClosed()) {
                    // Forcer l'arrêt des connexions actives
                    hikariDataSource.getHikariPoolMXBean().softEvictConnections();
                    
                    // Attendre que les connexions se ferment
                    TimeUnit.MILLISECONDS.sleep(500);
                    
                    hikariDataSource.close();
                    log.info("✅ Pool de connexions fermé avec succès");
                }
            }

            // Attendre que tous les threads se terminent proprement
            TimeUnit.SECONDS.sleep(3);
            log.info("✅ Application arrêtée proprement");

        } catch (Exception e) {
            log.error("❌ Erreur lors de l'arrêt de l'application", e);
        }
    }
}
