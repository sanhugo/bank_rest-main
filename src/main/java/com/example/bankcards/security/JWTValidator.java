package com.example.bankcards.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class JWTValidator {
    private final JWTDecrypter jwtDecrypter;

    public boolean validate(String username, UserDetails user, String token) {
        return username.equals(user.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return jwtDecrypter.getClaimsFromToken(token).getExpiration().before(new Date());
    }
}
