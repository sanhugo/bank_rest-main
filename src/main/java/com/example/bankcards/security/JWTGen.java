package com.example.bankcards.security;

import com.example.bankcards.config.JwtConfig;
import com.example.bankcards.dto.user.UserJWTDTO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Генератор JWT-токенов
 */
@Component
public class JWTGen {
    private final JwtConfig jwtConfig;

    public JWTGen(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    public String generateToken(@RequestBody UserJWTDTO dto) {
        SecretKey key = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(dto.getLogin())
                .claim("roles", dto.getRoles())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+jwtConfig.getExpiration()))
                .signWith(key)
                .compact();
    }
}
