package com.amberstudio.common;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long customerTokenExpiry;
    private final long adminTokenExpiry;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.customer-token-expiry}") long customerTokenExpiry,
            @Value("${jwt.admin-token-expiry}") long adminTokenExpiry) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.customerTokenExpiry = customerTokenExpiry;
        this.adminTokenExpiry = adminTokenExpiry;
    }

    public String generateCustomerToken(Long customerId, String openid) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(customerId))
                .claim("role", "CUSTOMER")
                .claim("openid", openid)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + customerTokenExpiry * 1000))
                .signWith(key)
                .compact();
    }

    public String generateAdminToken(Long userId, String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", "ADMIN")
                .claim("username", username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + adminTokenExpiry * 1000))
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseToken(token);
            return !claims.getExpiration().before(new Date());
        } catch (JwtException e) {
            return false;
        }
    }

    public Long getUserId(String token) {
        return Long.parseLong(parseToken(token).getSubject());
    }

    public String getRole(String token) {
        return parseToken(token).get("role", String.class);
    }
}