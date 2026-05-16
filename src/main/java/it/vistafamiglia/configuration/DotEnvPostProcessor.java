package it.vistafamiglia.configuration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Charge le fichier .env depuis la racine du projet avant que Spring n'initialise
 * le contexte applicatif. Les variables d'environnement système ont toujours la priorité.
 */
public class DotEnvPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Path envFile = Paths.get(".env");
        if (!Files.exists(envFile)) {
            return;
        }

        Map<String, Object> props = new HashMap<>();
        try {
            Files.lines(envFile)
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#") && line.contains("="))
                .forEach(line -> {
                    int idx = line.indexOf('=');
                    String key = line.substring(0, idx).trim();
                    String value = line.substring(idx + 1).trim();
                    if ((value.startsWith("\"") && value.endsWith("\""))
                            || (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    // Ne pas écraser une variable d'environnement système déjà définie
                    if (System.getenv(key) == null) {
                        props.put(key, value);
                    }
                });
        } catch (IOException ignored) {
        }

        if (!props.isEmpty()) {
            // Priorité basse : les propriétés Spring et les vars système passent avant
            environment.getPropertySources().addLast(new MapPropertySource("dotenv", props));
        }
    }
}
