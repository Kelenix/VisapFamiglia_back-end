package it.vistafamiglia.vistafamilgia.securite;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre d'authentification JWT pour Spring Security
 *
 * Ce filtre intercepte toutes les requêtes HTTP et vérifie la présence et la validité
 * des tokens JWT dans l'en-tête Authorization. Il s'exécute avant chaque requête
 * pour établir le contexte d'authentification de l'utilisateur.
 *
 * Fonctionnement :
 * 1. Intercepte chaque requête HTTP
 * 2. Vérifie la présence du header Authorization avec "Bearer <token>"
 * 3. Valide le format et la structure du token JWT
 * 4. Extrait le nom d'utilisateur du token
 * 5. Charge les détails de l'utilisateur depuis la base de données
 * 6. Vérifie la validité du token (expiration, signature)
 * 7. Établit le contexte d'authentification Spring Security
 *
 * Utilise Lombok @Slf4j pour la journalisation et @RequiredArgsConstructor pour l'injection de dépendances.
 */

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthentificationFilter extends OncePerRequestFilter {

    private  final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    /**
     * Méthode principale du filtre qui traite chaque requête HTTP
     *
     * Cette méthode est appelée pour chaque requête et implémente la logique
     * d'authentification JWT. Elle gère gracieusement les erreurs pour éviter
     * de bloquer les requêtes en cas de problème avec le token.
     *
     * @param request La requête HTTP entrante
     * @param response La réponse HTTP sortante
     * @param filterChain La chaîne de filtres à exécuter
     * @throws ServletException En cas d'erreur de servlet
     * @throws IOException En cas d'erreur d'entrée/sortie
     */

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String requestURI = request.getRequestURI();
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        log.debug("Processing request: {} with auth header: {}", requestURI, authHeader != null ? "present" : "absent");

        //Ignorer le traitement JWT s’il n’y a pas d’en-tête Authorization ou s’il ne commence pas par « Bearer »
        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No valid Authorization header found, skipping JWT processing for: {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        // Ignorer le traitement JWT si le jeton est vide, nul ou uniquement des espaces
        if(jwt == null || jwt.trim().isEmpty()){
            log.debug("Saut du traitement JWT - jeton vide ou nul pour la demande : {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // Validation supplémentaire : assurez-vous que le jeton a la structure JWT de base (3 parties séparées par des points)
        if (!jwt.contains(".") || jwt.split("\\.").length != 3) {
            log.debug("Ignorance du traitement JWT - format de jeton non valide pour la demande : {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String username = jwtService.extraitUsername(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("Authentification JWT réussie pour l’utilisateur : {} sur demande: {}", username, requestURI);
                }
            }
        } catch (Exception e) {
            // Consignez l’erreur, mais n’échouez pas la demande, continuez simplement sans authentification.
            log.warn("Échec du traitement du jeton JWT pour la demande {}: {}", requestURI, e.getMessage());
        }
        filterChain.doFilter(request, response);
    }
}
