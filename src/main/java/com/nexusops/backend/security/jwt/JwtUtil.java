package com.nexusops.backend.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.security.Key;
import java.util.Base64; // Standard Java - No library needed
import java.util.Date;


import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // Pulls from application.yml or Railway Environment Variables
    @Value("${nexusops.jwt.secret}")
    private String secretKey;



    // 24 hours (86,400,000 ms)
    private final long EXPIRATION_TIME = 86400000;

    /**
     * Converts the String secret from your config into a secure Key object.
     * We use HMAC-SHA for HS256 signing.
     */
    /**
     * Uses standard Java Base64 to turn your secret string into a real Key.
     */
    private Key getSigningKey() {
        // This converts your secret string into a byte array
        byte[] keyBytes = Base64.getDecoder().decode(this.secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String email, String tenantId, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("tenantId", tenantId)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractTenantId(String token) {
        return extractAllClaims(token).get("tenantId", String.class);
    }

    public boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }
}