package com.todo.list.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // Clé secrète de signature (doit faire au moins 256 bits pour HS256)
    private final String jwtSecret = "v9y$B&E)H@McQfTjWnZr4u7x!z%C*F-JaNdRgUkXp2s5v8y/B?D(G+KbPeShVmYq";
    private final long jwtExpirationInMs = 604800000; // Expiration : 7 jours

    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /// Génère un token JWT basé sur le nom d'utilisateur
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSignKey(), Jwts.SIG.HS256)
                .compact();
    }

    /// Récupère le nom d'utilisateur contenu dans le token JWT
    public String getUsernameFromJWT(String token) {
        return Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /// Valide l'intégrité et l'expiration du token JWT
    public boolean validateToken(String authToken) {
        try {
            Jwts.parser().verifyWith(getSignKey()).build().parseSignedClaims(authToken);
            return true;
        } catch (Exception ex) {
            // Le token est invalide, expiré ou corrompu
        }
        return false;
    }
}
