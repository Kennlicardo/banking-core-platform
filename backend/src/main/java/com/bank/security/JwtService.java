package com.bank.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.expiration}") private long expiration;
    @Value("${app.jwt.refresh-expiration}") private long refreshExpiration;

    public String generateToken(String subject, Map<String, Object> claims) {
        return buildToken(subject, claims, expiration);
    }

    public String generateRefreshToken(String subject) {
        return buildToken(subject, Map.of(), refreshExpiration);
    }

    private String buildToken(String subject, Map<String, Object> claims, long exp) {
        return Jwts.builder()
                .claims(claims).subject(subject)
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + exp))
                .signWith(getKey()).compact();
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, String username) {
        try {
            return extractUsername(token).equals(username) && !isExpired(token);
        } catch (JwtException e) { return false; }
    }

    private boolean isExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    private Claims extractClaims(String token) {
        return Jwts.parser().verifyWith((javax.crypto.SecretKey) getKey()).build()
                .parseSignedClaims(token).getPayload();
    }

    private Key getKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public long getExpiration() { return expiration; }
}
