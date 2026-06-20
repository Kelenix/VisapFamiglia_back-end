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
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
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
        httpSecurity
                // CSRF désactivé : la protection est assurée par la combinaison
                // httpOnly cookie (anti-XSS) + SameSite=Lax (anti-CSRF) + JWT validation.
                // Le double-submit XSRF-TOKEN est incompatible avec le proxy Angular en dev
                // et redondant avec SameSite=Lax en production.
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors->cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth->auth
                    //Endpoints public
                        .requestMatchers("/actuator/health").permitAll()
                        // Endpoint d'initialisation CSRF — public, non ignoré → force le cookie XSRF-TOKEN
                        .requestMatchers("/api/v1/csrf-init").permitAll()
                        .requestMatchers("/api/v1/auth/login", "/api/v1/auth/login/agent").permitAll()
                        .requestMatchers("/api/v1/auth/check-role").permitAll()
                        .requestMatchers("/api/v1/auth/check-email").permitAll()
                        .requestMatchers("/api/v1/auth/register", "/api/v1/auth/register/**").permitAll()
                        .requestMatchers("/api/v1/auth/logout", "/api/v1/auth/info-profile").permitAll()
                        .requestMatchers("/api/v1/auth/forgot-password", "/api/v1/auth/reset-password").permitAll()
                        .requestMatchers("/api/v1/auth/verify-email", "/api/v1/auth/resend-verification").permitAll()
                        .requestMatchers("/api/v1/reference/**").permitAll()
                        .requestMatchers("/api/v1/student/**").authenticated()
                        .requestMatchers("/api/v1/students/**").authenticated()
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
                .requestMatchers("/api/v1/users/**").authenticated()
                .requestMatchers("/api/v1/dossiers/**").authenticated()
                .requestMatchers("/api/v1/documents/**").authenticated()
                .requestMatchers("/api/v1/parent-links/**").authenticated()
                .requestMatchers("/api/v1/parent/**").authenticated()
                .requestMatchers("/api/v1/parent-profile/**").authenticated()
                .requestMatchers("/api/v1/guarant-assignments/**").authenticated()
                .requestMatchers("/api/v1/agent/**").authenticated()
                .requestMatchers("/api/v1/admin/**").authenticated()
                .requestMatchers("/api/v1/notifications/**").authenticated()
                .requestMatchers("/api/v1/messaging/**").authenticated()
                .requestMatchers("/api/v1/contact-requests/**").authenticated()
                .requestMatchers("/api/v1/exam-assistance/submit").permitAll()
                .requestMatchers("/api/v1/exam-assistance/**").authenticated()
                .requestMatchers("/api/v1/premium-packs/public").permitAll()
                .requestMatchers("/api/v1/premium-packs/**").authenticated()
                .requestMatchers("/api/v1/testimonials/public").permitAll()
                .requestMatchers("/api/v1/testimonials/**").authenticated()
                .requestMatchers("/api/v1/site-services/public").permitAll()
                .requestMatchers("/api/v1/site-services/**").authenticated()


                // User management
                .requestMatchers(HttpMethod.GET, "/api/v1/users/profile-user-connecte").authenticated()
                .requestMatchers(HttpMethod.PATCH, "/api/v1/users/update-profile-user-connecte").authenticated()
                )
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::deny))
                .authenticationProvider(daoAuthenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                // Force l'émission du cookie XSRF-TOKEN sur chaque réponse (Spring Security 6 lazy loading)
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class);
        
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
        // Spring Security 6.x : le constructeur sans argument est déprécié.
        // On passe le UserDetailsService au constructeur, le comportement est identique.
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
        return daoAuthenticationProvider;

    }
}
