package it.vistafamiglia.securite;

import it.vistafamiglia.user.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;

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

    private final JwtService jwtService;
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

        // 1. Lire le JWT depuis le cookie httpOnly (priorité)
        String jwt = extractFromCookie(request, "authToken");

        // 2. Fallback : header Authorization: Bearer (compatibilité)
        if (jwt == null) {
            final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                jwt = authHeader.substring(7);
            }
        }

        if (jwt == null || jwt.isBlank() || jwt.split("\\.").length != 3) {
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

                    // Sliding session : si le token a moins de 50% de TTL restant,
                    // on régénère un JWT frais et on ré-émet le cookie httpOnly.
                    // Une activité régulière maintient la session indéfiniment ;
                    // une inactivité > TTL force la reconnexion.
                    maybeSlideSession(jwt, userDetails, response);
                }
            }
        } catch (Exception e) {
            // Consignez l’erreur, mais n’échouez pas la demande, continuez simplement sans authentification.
            log.warn("Échec du traitement du jeton JWT pour la demande {}: {}", requestURI, e.getMessage());
        }
        filterChain.doFilter(request, response);
    }

    /**
     * Si le JWT courant a consommé plus de 50% de sa durée de vie, génère
     * un nouveau token avec un TTL frais et le ré-émet via le cookie httpOnly.
     * Aucun changement côté client : le cookie est simplement remplacé.
     */
    private void maybeSlideSession(String currentToken, UserDetails userDetails, HttpServletResponse response) {
        try {
            long ttl = jwtService.getAccessTokenTtlSeconds();
            long remaining = jwtService.getRemainingValiditySeconds(currentToken);
            if (remaining <= 0 || remaining > ttl / 2) {
                return; // Token encore frais (> 50% TTL) ou invalide
            }

            // userDetails est une instance User dans cette application
            if (!(userDetails instanceof User user)) {
                return;
            }

            String newToken = jwtService.genereLeToken(user, Map.of("roles", user.getRoles()));
            ResponseCookie cookie = ResponseCookie.from("authToken", newToken)
                    .httpOnly(true)
                    .secure(false)   // true en production (HTTPS) — aligné avec AuthController
                    .sameSite("Lax")
                    .maxAge(Duration.ofSeconds(ttl))
                    .path("/")
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            log.debug("Sliding session : cookie authToken renouvelé pour {} ({}s restants → {}s)",
                    user.getEmail(), remaining, ttl);
        } catch (Exception e) {
            // Échec du renouvellement non bloquant : le token actuel reste valide.
            log.debug("Sliding session non appliquée : {}", e.getMessage());
        }
    }

    private String extractFromCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }
}
