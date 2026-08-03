package Yuno_Ball.Futsal.Security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

// Uses the jjwt library (io.jsonwebtoken:jjwt-api / jjwt-impl / jjwt-jackson).
// Add these three to your pom.xml alongside spring-boot-starter-security.
@Service
public class JwtService {

    // Pulled from application.properties (jwt.secret=... , jwt.expiration-ms=...)
    // via @Value, instead of hardcoding a secret directly in code - keeps
    // the actual secret out of version control if application.properties
    // is excluded from git, and lets you use different secrets per environment.
    @org.springframework.beans.factory.annotation.Value("${jwt.secret}")
    private  String secretKeyString;

    @org.springframework.beans.factory.annotation.Value("${jwt.expiration-ms}")
    private long expirationMs;

    // Converts your raw secret string into the SecretKey object the
    // jjwt library needs for HMAC-SHA signing.
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKeyString.getBytes());
    }

    // Called by AuthController right after a successful login - builds
    // a signed token containing the username as its "subject."
    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiry)
                // Signs the token with your secret key - this is what
                // makes the token tamper-proof. If anyone edits the
                // payload (e.g. changes the username inside it) without
                // the secret key, the signature check below fails.
                .signWith(getSigningKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Generic helper: parses the token's claims once, then applies
    // whatever extractor function the caller passes in (getSubject,
    // getExpiration, etc.) - avoids duplicating the parsing logic for
    // every different claim you might want to read.
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }

    // Called on every incoming request by JwtAuthenticationFilter -
    // confirms the token belongs to the user it claims to, and hasn't
    // expired yet.
    public boolean isTokenValid(String token, String expectedUsername) {
        String usernameInToken = extractUsername(token);
        Date expiration = extractClaim(token, Claims::getExpiration);
        return usernameInToken.equals(expectedUsername) && expiration.after(new Date());
    }
}
