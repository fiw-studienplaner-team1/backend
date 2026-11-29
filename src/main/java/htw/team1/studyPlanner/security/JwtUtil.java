package htw.team1.studyPlanner.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

// Erzeugt und prueft JSON Web Tokens (JWT).
// Secret und Gueltigkeitsdauer kommen aus den Properties (app.jwt.secret, app.jwt.expiration-time in Millisekunden).
@Component
public class JwtUtil {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final String secretKey;
    private final long expirationTime;

    public JwtUtil(@Value("${app.jwt.secret}") String secretKey,
                   @Value("${app.jwt.expiration-time}") long expirationTime) {
        this.secretKey = secretKey;
        this.expirationTime = expirationTime;
    }

    // Erzeugt einen Token fuer den User. Als Subject steht die User-ID im Token (kein Passwort, keine sensiblen Daten).
    public String generateToken(Long userId) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSigningKey())
                .compact();
    }

    // Liest die User-ID aus dem Subject des Tokens. Wirft eine Exception, wenn der Token ungueltig ist.
    public Long extractUserId(String token) {
        return Long.valueOf(getClaims(token).getSubject());
    }

    // Prueft Signatur und Ablaufzeit des Tokens
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            logger.warn("Token ungueltig: {}", e.getMessage());
            return false;
        }
    }

    // Wirft u. a. ExpiredJwtException (abgelaufen), SignatureException (manipuliert), MalformedJwtException (falsches Format)
    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
}