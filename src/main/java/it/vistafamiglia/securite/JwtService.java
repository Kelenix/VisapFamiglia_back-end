package it.vistafamiglia.securite;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * Service de gestion des tokens JWT (JSON Web Tokens)
 *
 * Ce service gère la création, validation et extraction des informations
 * des tokens JWT utilisés pour l'authentification des utilisateurs.
 *
 * Fonctionnalités principales :
 * - Génération de tokens JWT avec des claims personnalisés
 * - Extraction d'informations depuis les tokens (username, expiration, etc.)
 * - Validation de la validité des tokens (expiration, signature)
 * - Gestion automatique de la clé de signature et de la durée de vie
 *
 * Configuration via application.properties :
 * - jwt.secret : Clé secrète pour signer les tokens (encodée en Base64)
 * - jwt.access-token-ttl-seconds : Durée de vie des tokens en secondes
 *
 * Utilise la bibliothèque jjwt pour la manipulation des tokens JWT.
 */

@Service
public class JwtService {

    /**
     * Clé secrète utilisée pour signer et vérifier les tokens JWT
     * Générée à partir de la propriété jwt.secret de la configuration
     */
    private final SecretKey signingKey;

    /**
     * Durée de vie des tokens d'accès en secondes
     * Configurée via la propriété jwt.access-token-ttl-seconds
     */
    private final long accessTokenTtlSeconds;

    /**
     * Constructeur qui initialise la clé de signature et la durée de vie
     *
     * @param secret Clé secrète depuis la configuration (peut être en Base64 ou non)
     * @param accessTokenTtlSeconds Durée de vie des tokens en secondes
     */
    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-ttl-seconds}") long accessTokenTtlSeconds
    ) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(ensureBase64(secret)));
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    /**
     * Extrait le nom d'utilisateur depuis un token JWT
     *
     * @param token Le token JWT à analyser
     * @return Le nom d'utilisateur (subject) du token
     */
    public String extraitUsername(String token ) {
        return extractClain(token, Claims::getSubject);
    }

    /**
     * Extrait une information spécifique depuis un token JWT
     *
     * Cette méthode générique permet d'extraire n'importe quelle claim
     * du token en utilisant une fonction de résolution.
     *
     * @param <T> Le type de la valeur à extraire
     * @param token Le token JWT à analyser
     * @param claimsResolver Fonction qui extrait la valeur souhaitée depuis les claims
     * @return La valeur extraite du token
     */
    private <T> T extractClain(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder().setSigningKey(signingKey).build()
                .parseClaimsJws(token).getBody();
        return claimsResolver.apply(claims);
    }

    /**
     * Génère un nouveau token JWT pour un utilisateur
     *
     * Crée un token avec :
     * - Les claims personnalisés fournis (ex: rôles, permissions)
     * - Le nom d'utilisateur comme subject
     * - La date de création et d'expiration
     * - La signature HMAC-SHA256
     *
     * @param userDetails Détails de l'utilisateur pour lequel générer le token
     * @param extraClaims Claims supplémentaires à inclure dans le token
     * @return Le token JWT généré
     */
    public String genereLeToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(accessTokenTtlSeconds);
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Vérifie si un token JWT est valide pour un utilisateur donné
     *
     * Un token est considéré valide si :
     * - Le nom d'utilisateur correspond à celui de l'utilisateur
     * - Le token n'est pas expiré
     * - La signature est correcte (vérifiée implicitement lors de l'extraction)
     *
     * @param token Le token JWT à valider
     * @param userDetails Les détails de l'utilisateur à vérifier
     * @return true si le token est valide, false sinon
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extraitUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    /**
     * Vérifie si un token JWT est expiré
     *
     * @param token Le token JWT à vérifier
     * @return true si le token est expiré, false sinon
     */
    private boolean isTokenExpired(String token) {
        return  extractExpiration(token).before(new Date());
    }

    /**
     * Retourne la durée de vie configurée des tokens en secondes.
     * Utilisé par le mécanisme de sliding session pour déterminer si un token
     * approche de son expiration.
     */
    public long getAccessTokenTtlSeconds() {
        return accessTokenTtlSeconds;
    }

    /**
     * Retourne le nombre de secondes restantes avant expiration du token.
     * Retourne 0 si le token est déjà expiré ou invalide.
     */
    public long getRemainingValiditySeconds(String token) {
        try {
            long expMillis = extractExpiration(token).getTime();
            long nowMillis = System.currentTimeMillis();
            long remaining = (expMillis - nowMillis) / 1000L;
            return Math.max(0L, remaining);
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * Extrait la date d'expiration d'un token JWT
     *
     * @param token Le token JWT à analyser
     * @return La date d'expiration du token
     */
    private Date extractExpiration(String token) {
        return extractClain(token, Claims::getExpiration);
    }


    /**
     * S'assure qu'une clé secrète est encodée en Base64
     *
     * Si la clé n'est pas déjà en Base64, elle est automatiquement encodée.
     * Cela permet d'utiliser soit des clés en Base64 soit des clés en texte brut.
     *
     * @param secret La clé secrète à traiter
     * @return La clé encodée en Base64
     */
    private String ensureBase64(String secret) {
        // S’il n’est pas en base64, coded-base64-encode fournit des octets de chaîne
        try {
            Decoders.BASE64.decode(secret);
            return secret;
        }catch (Exception e) {
            return Base64.getEncoder().encodeToString(secret.getBytes());
        }
    }

}
