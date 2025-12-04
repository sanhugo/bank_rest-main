package com.example.bankcards.config;

import com.example.bankcards.service.UserService;
import com.example.bankcards.security.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

/**
 * Конфигурация менеджера аутентификации
 */

@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@Configuration
public class SecurityConfig {
    @Bean
    public AuthenticationManager authenticationManager(UserService userService,
                                                       PasswordEncoder pe){
        DaoAuthenticationProvider dao = new  DaoAuthenticationProvider();
        dao.setUserDetailsService(userService);
        dao.setPasswordEncoder(pe.encoder());
        return new ProviderManager(dao);
    }
}
