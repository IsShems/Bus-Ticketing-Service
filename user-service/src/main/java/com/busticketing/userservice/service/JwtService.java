package com.busticketing.userservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public String generateToken(String email, UUID userId) {
        log.info("Generating JWT token for email: {}", email);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId.toString());

        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();

        log.info("JWT token generated successfully");
        return token;
    }

    public String extractEmail(String token) {
        String email = extractAllClaims(token).getSubject();
        log.info("Extracted email from token: {}", email);
        return email;
    }

    public UUID extractUserId(String token) {
        String userId = extractAllClaims(token).get("userId", String.class);
        return UUID.fromString(userId);
    }

    public boolean isTokenValid(String token, String email) {
        String tokenEmail = extractEmail(token);
        boolean isValid = tokenEmail.equals(email) && !isTokenExpired(token);

        log.info("Token validation result: {}", isValid);
        return isValid;
    }

    private boolean isTokenExpired(String token) {
        boolean expired = extractAllClaims(token)
                .getExpiration()
                .before(new Date());

        if (expired) {
            log.warn("JWT token is expired");
        }

        return expired;
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}