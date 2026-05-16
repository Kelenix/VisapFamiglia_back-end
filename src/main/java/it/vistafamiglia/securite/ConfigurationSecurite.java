package it.vistafamiglia.securite;


import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


import java.util.Arrays;
import java.util.List;

/**
 * Configuration principale de la sécurité Spring Security
 *
 * Cette classe configure l'ensemble du système de sécurité de l'application :
 * - Authentification JWT stateless (sans session)
 * - Autorisation basée sur les rôles et les endpoints
 * - Configuration CORS pour les requêtes cross-origin
 * - Gestion des filtres de sécurité
 * - Configuration de l'authentification
 *
 * Architecture de sécurité :
 * 1. JWT Authentication Filter : Vérifie les tokens JWT
 * 2. Dao Authentication Provider : Authentifie avec la base de données
 * 3. Method Security : Sécurité au niveau des méthodes avec @PreAuthorize
 * 4. Endpoint Security : Sécurité basée sur les URLs et méthodes HTTP
 *
 * Utilise @EnableMethodSecurity pour activer la sécurité au niveau des méthodes
 * et @RequiredArgsConstructor pour l'injection automatique des dépendances.
 */

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class ConfigurationSecurite {
    
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthentificationFilter jwtAuthenticationFilter;

    /**
     * Configuration principale de la chaîne de filtres de sécurité
     *
     * Définit l'ordre et la configuration des filtres de sécurité :
     * - Désactive CSRF (Cross-Site Request Forgery) pour les APIs stateless
     * - Configure CORS pour les requêtes cross-origin
     * - Définit la politique de session (STATELESS pour JWT)
     * - Configure les règles d'autorisation par endpoint
     * - Configure l'authentification et les filtres
     *
     * @param /http/ Configuration HTTP Security à personnaliser
     * @return SecurityFilterChain configurée
     * @throws Exception En cas d'erreur de configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.csrf(AbstractHttpConfigurer::disable)
                .cors(cors->cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth->auth
                    //Endpoints public
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/h2/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/reference/**").permitAll()
                        .requestMatchers("/api/student/**").authenticated()
                        .requestMatchers("/api/students/**").authenticated()
                        .requestMatchers(
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs",
                            "/v3/api-docs/**",
                            "/webjars/**"
                        ).permitAll()
                        .requestMatchers("/error").permitAll()

                //Profiles étudiants
                // Dashboard étudiant (contenant le message de bien venue)
                
                // Endpoints protégés par JWT
                .requestMatchers("/api/users/**").authenticated()
                .requestMatchers("/api/dossiers/**").authenticated()
                .requestMatchers("/api/documents/**").authenticated()
                .requestMatchers("/api/parent-links/**").authenticated()
                .requestMatchers("/api/parent/**").authenticated()
                .requestMatchers("/api/parent-profile/**").authenticated()
                .requestMatchers("/api/guarant-assignments/**").authenticated()
                .requestMatchers("/api/agent/**").authenticated()
                .requestMatchers("/api/admin/**").authenticated()
                .requestMatchers("/api/notifications/**").authenticated()
                .requestMatchers("/api/messaging/**").authenticated()


                // User management
                .requestMatchers(HttpMethod.GET, "/api/users/profile-user-connecte").authenticated()
                .requestMatchers(HttpMethod.PATCH, "/api/users/update-profile-user-connecte").authenticated()
                )
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .authenticationProvider(daoAuthenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return httpSecurity.build();
    }

    /**
     * Configuration CORS (Cross-Origin Resource Sharing)
     *
     * Permet aux applications frontend d'accéder à l'API depuis des domaines différents :
     * - Origines autorisées : Toutes (*) - à restreindre en production
     * - Méthodes HTTP autorisées : GET, POST, PUT, DELETE, PATCH, OPTIONS
     * - Headers autorisés : Tous les headers
     * - Credentials : Autorise l'envoi de cookies et headers d'authentification
     * - Headers exposés : Authorization et Content-Type pour le frontend
     *
     * @return CorsConfigurationSource configurée
     */
    @org.springframework.beans.factory.annotation.Value("${app.cors.allowed-origins:http://localhost:4200,http://localhost:4201}")
    private String allowedOriginsConfig;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Origines autorisées configurables (liste séparée par des virgules)
        List<String> origins = Arrays.asList(allowedOriginsConfig.split(","));
        configuration.setAllowedOrigins(origins);

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Bean AuthenticationManager pour l'authentification
     *
     * Gère l'authentification des utilisateurs via :
     * - UsernamePasswordAuthenticationToken
     * - DaoAuthenticationProvider configuré
     * - UserDetailsService pour charger les utilisateurs
     *
     * @param /config Configuration d'authentification Spring
     * @return AuthenticationManager configuré
     * @throws Exception En cas d'erreur de configuration
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws  Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * Provider d'authentification basé sur la base de données
     *
     * Configure l'authentification pour :
     * - Charger les utilisateurs via UserDetailsService
     * - Encoder et vérifier les mots de passe via PasswordEncoder
     * - Gérer l'authentification des comptes utilisateurs
     *
     * @return DaoAuthenticationProvider configuré
     */
    @Bean
    public AuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
        return daoAuthenticationProvider;

    }
}
