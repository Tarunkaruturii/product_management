package com.example.product_management.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String SECRET =
            "THIS_IS_A_256_BIT_SECRET_KEY_FOR_TARUN_APP_1234567890ABCDE";

    private final SecretKey secretKey = Keys.hmacShaKeyFor(SECRET.getBytes());

    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;

    // ✔ Generate token
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)                      // old API
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(secretKey, SignatureAlgorithm.HS256)   // old API
                .compact();
    }

    // ✔ Extract username
    public String getUsername(String token) {
        return getClaims(token).getSubject();
    }

    // ✔ Extract role
    public String getRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // ✔ Validate
    public boolean isValidToken(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    // ✔ Parse claims
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()                       // old API
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
