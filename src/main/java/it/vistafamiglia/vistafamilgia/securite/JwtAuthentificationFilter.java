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

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthentificationFilter extends OncePerRequestFilter {

    private  final JwtService jwtService;
    private final UserDetailsService userDetailsService;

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
