package it.vistafamiglia.configuration;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;


/**
 * Configuration de la base de données pour l'application VisApp Famiglia.
 *
 * <p>Cette classe configure le pool de connexions HikariCP et les paramètres
 * de base de données. Elle utilise les propriétés Spring Boot pour la configuration
 * et optimise les paramètres du pool de connexions pour éviter les fuites mémoire
 * et assurer des performances optimales.</p>
 *
 * <p>La configuration inclut des paramètres spécifiques pour :
 * <ul>
 *   <li>La détection des fuites de connexions</li>
 *   <li>La validation des connexions</li>
 *   <li>La gestion de la taille du pool</li>
 *   <li>Les timeouts de connexion et d'inactivité</li>
 * </ul></p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see HikariDataSource
 * @see JdbcTemplate
 */
@Configuration
public class ConfigurationDataBase {

    /** URL de connexion à la base de données */
    @Value("${spring.datasource.url}")
    private String url;

    /** Nom d'utilisateur pour la base de données */
    @Value("${spring.datasource.username}")
    private String username;

    /** Mot de passe pour la base de données */
    @Value("${spring.datasource.password}")
    private String password;

    /** Classe du pilote JDBC */
    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;

    /**
     * Configuration du pool de connexions HikariCP.
     *
     * <p>Ce bean configure le pool de connexions principal de l'application
     * avec des paramètres optimisés pour la production. HikariCP est choisi
     * pour ses performances exceptionnelles et sa gestion efficace de la mémoire.</p>
     *
     * <p>La configuration inclut :
     * <ul>
     *   <li><strong>Détection des fuites :</strong> Seuil de 1 minute pour détecter les connexions non fermées</li>
     *   <li><strong>Validation :</strong> Test de connexion avec "SELECT 1" et timeout de 5 secondes</li>
     *   <li><strong>Taille du pool :</strong> Maximum 10 connexions, minimum 5 en veille</li>
     *   <li><strong>Timeouts :</strong> Connexion (20s), inactivité (5min), durée de vie (20min)</li>
     * </ul></p>
     *
     * @return DataSource configuré avec HikariCP
     */
    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driverClassName);


        // Configuration pour éviter les fuites mémoire
        dataSource.setLeakDetectionThreshold(30000); // 30 secondes
        dataSource.setConnectionTestQuery("SELECT 1");
        dataSource.setValidationTimeout(3000); // 3 secondes
        dataSource.setAllowPoolSuspension(false);
        dataSource.setRegisterMbeans(false);
        
        // Configuration du pool optimisée
        dataSource.setPoolName("VisAppHikariCP");
        dataSource.setMaximumPoolSize(5); // Réduit pour éviter les fuites
        dataSource.setMinimumIdle(2); // Réduit pour éviter les fuites
        dataSource.setIdleTimeout(180000); // 3 minutes (réduit)
        dataSource.setMaxLifetime(600000); // 10 minutes (réduit)
        dataSource.setConnectionTimeout(15000); // 15 secondes (réduit)
        
        // Configuration pour un arrêt propre
        dataSource.setInitializationFailTimeout(1);
        dataSource.setIsolateInternalQueries(false);

        return dataSource;
    }

    /**
     * Configuration du JdbcTemplate pour les opérations JDBC directes.
     *
     * <p>Ce bean fournit un JdbcTemplate configuré avec le DataSource principal.
     * Il permet d'effectuer des requêtes SQL directes quand les repositories
     * JPA ne sont pas suffisants ou pour des opérations de maintenance.</p>
     *
     * @param dataSource Le DataSource principal configuré
     * @return JdbcTemplate configuré
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}