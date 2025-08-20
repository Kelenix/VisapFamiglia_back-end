package it.vistafamiglia.vistafamilgia.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


/**
 * Configuration pour l'encodage des mots de passe
 *
 * Cette classe de configuration Spring définit le bean PasswordEncoder
 * qui sera utilisé dans toute l'application pour :
 * - Encoder les mots de passe lors de l'inscription des utilisateurs
 * - Vérifier les mots de passe lors de la connexion
 * - Assurer la sécurité des mots de passe stockés en base de données
 *
 * Choix de BCrypt :
 * - Algorithme de hachage unidirectionnel et sécurisé
 * - Inclut automatiquement un "salt" pour éviter les attaques par table arc-en-ciel
 * - Facteur de travail configurable pour s'adapter à la puissance des machines
 * - Recommandé par OWASP et largement utilisé en production
 *
 * Le bean est automatiquement injecté dans :
 * - UserService pour l'encodage des mots de passe
 * - DaoAuthenticationProvider pour la vérification des mots de passe
 * - Toute autre classe nécessitant l'encodage de mots de passe
 */

@Configuration
public class ConfigurationMotPasse {

    /**
     * Bean Spring pour l'encodage des mots de passe
     *
     * Ce bean configure BCrypt avec les paramètres par défaut :
     * - Force de travail : 10 (équilibre entre sécurité et performance)
     * - Salt automatique : généré automatiquement pour chaque mot de passe
     * - Compatibilité : avec les versions précédentes de BCrypt
     *
     * @return Instance de BCryptPasswordEncoder configurée
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
