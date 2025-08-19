package it.vistafamiglia.vistafamilgia.configuration;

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
 * Cette classe fait le listening des evenement lié a l'application
 */
@Slf4j
@Configuration
public class ConfigurationDarret {

    @Autowired
    private DataSource dataSource;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("🚀 Application VisApp Famiglia démarrée avec succès !");
        log.info("📊 Pool de connexions HikariCP initialisé");
    }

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
                    hikariDataSource.close();
                    log.info("✅ Pool de connexions fermé avec succès");
                }
            }

            // Attendre un peu pour que tous les threads se terminent
            TimeUnit.SECONDS.sleep(2);
            log.info("✅ Application arrêtée proprement");

        } catch (Exception e) {
            log.error("❌ Erreur lors de l'arrêt de l'application", e);
        }
    }
}
