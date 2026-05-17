package it.vistafamiglia.securite;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Force le chargement du CsrfToken à chaque requête en Spring Security 6.
 * Sans ce filtre, le cookie XSRF-TOKEN n'est pas émis sur les réponses GET,
 * ce qui empêche Angular de lire le token pour ses requêtes POST/PUT/DELETE.
 */
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token != null) {
            token.getToken(); // déclenche le chargement paresseux → émet le cookie
        }
        filterChain.doFilter(request, response);
    }
}
