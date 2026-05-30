package it.vistafamiglia.dossier.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Nettoyage des dossiers sans propriétaire (owner NULL) au démarrage de l'application.
 *
 * <p>Ces lignes orphelines sont incompatibles avec la contrainte @ManyToOne(optional=false)
 * introduite sur VisaDossier.owner. Ce composant les supprime proprement avant que
 * l'application n'accepte des requêtes, garantissant la cohérence de la base de données.</p>
 *
 * <p>Ce runner est ordonné en priorité haute pour s'exécuter avant les autres composants
 * d'initialisation métier.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class DossierNullOwnerCleanup implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        try {
            // Compter d'abord les lignes concernées
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM visa_dossiers WHERE user_id IS NULL",
                Integer.class
            );

            if (count != null && count > 0) {
                log.warn("Nettoyage : {} dossier(s) avec owner NULL détecté(s) — suppression en cours...", count);
                int deleted = jdbcTemplate.update("DELETE FROM visa_dossiers WHERE user_id IS NULL");
                log.info("Nettoyage terminé : {} dossier(s) orphelin(s) supprimé(s)", deleted);
            } else {
                log.debug("Aucun dossier orphelin (owner NULL) trouvé — base de données cohérente");
            }
        } catch (Exception e) {
            // Ne jamais bloquer le démarrage de l'application
            log.warn("Erreur lors du nettoyage des dossiers orphelins (non bloquant): {}", e.getMessage());
        }
    }
}
