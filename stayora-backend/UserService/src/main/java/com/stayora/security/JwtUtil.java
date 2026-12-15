package com.stayora.security;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil 
{
    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${jwt.expiration:3600000}")
    private long expiration;

    // Generate JWT
    public String generateToken(UserDetails userDetails, long userId) 
    {
        String role = userDetails.getAuthorities().stream()
                .findFirst().map(authority -> authority.getAuthority()).orElse("");

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("role", role)
                .claim("userId", userId)
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis() + expiration)
                )
                .id(UUID.randomUUID().toString())
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    // Extract username/email
    public String extractUsername(String token) 
    {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // Validate JWT
    public boolean validateToken(
            String token,
            UserDetails userDetails) 
    {
        String username = extractUsername(token);

        return username.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }

    // Check expiration
    private boolean isTokenExpired(String token) 
    {
        return getClaims(token)
                .getExpiration()
                .before(new Date());
    }

    // Extract claims
    private Claims getClaims(String token) 
    {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .clockSkewSeconds(30)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Create signing key
    private SecretKey getSigningKey()
    {
        return Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8)
        );
    }
}
