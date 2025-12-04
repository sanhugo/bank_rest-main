package com.example.bankcards.security;

import com.example.bankcards.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * Расшифровщик JWT-токена
 */
@Component
public class JWTDecrypter {
    private final JwtConfig jwtConfig;

    public JWTDecrypter(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    public Claims getClaimsFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getUsername(String token){
        return getClaimsFromToken(token).getSubject();
    }
}
