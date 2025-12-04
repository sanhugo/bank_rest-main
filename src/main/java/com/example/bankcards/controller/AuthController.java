package com.example.bankcards.controller;

import com.example.bankcards.dto.user.UserJWTDTO;
import com.example.bankcards.dto.user.UserRegDTO;
import com.example.bankcards.service.UserService;
import com.example.bankcards.security.JWTGen;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер аутентификации (только для входа)
 */

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JWTGen jwtGen;
    private final UserService us;

    public AuthController(AuthenticationManager authManager, JWTGen jwtGen, UserService us) {
        this.authManager = authManager;
        this.jwtGen = jwtGen;
        this.us = us;
    }

    @PostMapping("/login")
    @Operation(
            summary=  "Авторизация и аутентификация пользователя"
    )
    public String generateToken(@RequestBody UserRegDTO dto) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(dto.getLogin(), dto.getPassword()));

        return jwtGen.generateToken(new UserJWTDTO(dto.getLogin(),us.findRolesByLogin(dto.getLogin())));
    }
}
