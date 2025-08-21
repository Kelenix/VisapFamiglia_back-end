package it.vistafamiglia.vistafamilgia.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration de l'API OpenAPI (Swagger) pour l'application VisApp Famiglia.
 *
 * <p>Cette classe configure la documentation automatique de l'API REST en utilisant
 * OpenAPI 3.0. Elle définit les métadonnées de l'API, les informations de contact,
 * la licence et les serveurs disponibles pour les développeurs et les consommateurs de l'API.</p>
 *
 * <p>La configuration inclut :
 * <ul>
 *   <li><strong>Informations générales :</strong> Titre, description, version de l'API</li>
 *   <li><strong>Contact :</strong> Informations de l'équipe VisApp et support</li>
 *   <li><strong>Licence :</strong> MIT License pour l'utilisation open source</li>
 *   <li><strong>Serveurs :</strong> Environnements de développement et de production</li>
 * </ul></p>
 *
 * <p>Cette configuration permet aux développeurs d'accéder à la documentation
 * interactive de l'API via l'interface Swagger UI accessible à l'URL
 * {@code /swagger-ui.html} après le démarrage de l'application.</p>
 *
 * @author VisApp Team
 * @version 1.0
 * @since 2025
 * @see OpenAPI
 * @see Info
 * @see Contact
 * @see License
 * @see Server
 */
@Configuration
public class ConfigurationOpenApi {

    /**
     * Configuration de l'API OpenAPI avec toutes les métadonnées.
     *
     * <p>Ce bean configure la documentation complète de l'API VisApp Famiglia
     * en définissant les informations essentielles pour les développeurs et
     * les consommateurs de l'API.</p>
     *
     * <p>La configuration inclut :
     * <ul>
     *   <li><strong>Titre :</strong> "VisApp Famiglia API" - Nom officiel de l'API</li>
     *   <li><strong>Description :</strong> Explication du but et du contexte de l'API</li>
     *   <li><strong>Version :</strong> 1.0.0 - Version actuelle de l'API</li>
     *   <li><strong>Contact :</strong> Équipe VisApp avec email et URL de support</li>
     *   <li><strong>Licence :</strong> MIT License pour l'utilisation et la distribution</li>
     *   <li><strong>Serveurs :</strong> URLs des environnements de développement et production</li>
     * </ul></p>
     *
     * <p>Cette configuration est utilisée par Swagger UI pour générer une interface
     * web interactive permettant de tester et explorer l'API directement depuis
     * le navigateur.</p>
     *
     * @return Configuration OpenAPI complète avec toutes les métadonnées
     */
    @Bean
    public OpenAPI configurationOpenAPI() {
        return  new OpenAPI()
                .info(new Info()
                    .title("VisApp Familia API")
                    .description("API Backend pour l'opplication Visapp Famglia - Plateforme Accompagnement" )
                    .version("1.0.0")
                    .contact(new Contact()
                            .name("Visapp Team")
                            .email("supportvisapp@gmail.com")
                            .url("https://visapp.com"))
                    .license(new License()
                            .name("MIT Licence")
                            .url("https://opensource.org/licenses/MIT"))).servers(List.of(
                        new Server()
                                .url("http://localhost:8081")
                                .description("Serveur de développement local"),
                        new Server()
                                .url("https://api.visapp.com")
                                .description("Serveur de production")
                ));


    }
}