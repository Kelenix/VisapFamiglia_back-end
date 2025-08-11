package it.vistafamiglia.vistafamilgia.securite;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.function.Function;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessTokenTtlSeconds;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-ttl-seconds}") long accessTokenTtlSeconds
    ) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(ensureBase64(secret)));
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    public String extractUsername(String token ) {
        return extractClain(token, Claims::getSubject);
    }

    private <T> T extractClain(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder().setSigningKey(signingKey).build()
                .parseClaimsJws(token).getBody();
        return claimsResolver.apply(claims);
    }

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
