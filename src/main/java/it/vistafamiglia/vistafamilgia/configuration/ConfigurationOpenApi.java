package it.vistafamiglia.vistafamilgia.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ConfigurationOpenApi {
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
                            .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                            new Server()
                                    .url("http://localhost:8081")
                                    .description("Serveur de développement local"),
                            new Server()
                                    .url("https://api.visapp.com")
                                    .description("Serveur de production")
                ));


    }
}
/**
 * La licence MIT, également appelée licence X11, est une licence de logiciel libre et open source,
 * initialement conçue par le Massachusetts Institute of Technology (MIT) pour le gestionnaire de fenêtres X11.
 *
 * --> https://appmaster.io/fr/glossary/licence-mit
 */