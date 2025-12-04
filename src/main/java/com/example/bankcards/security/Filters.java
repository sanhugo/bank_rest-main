package com.example.bankcards.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Фильтры для Spring Security по правам доступа различным пользвателям
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class Filters {
    private final JWTAuthFilter jwtAuthFilter;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/users/register","/swagger-ui/**","/v3/**").permitAll()
                        .requestMatchers("/api/transactions/new").hasAuthority("ROLE_USER")
                        .requestMatchers("/api/cards/request").hasAuthority("ROLE_USER")
                        .requestMatchers("/api/cards/blockCard").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/cards/add").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/cards/allcards").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/cards/me").hasAuthority("ROLE_USER")
                        .requestMatchers("/api/cards/activate").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/users/edit_rights").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/users/**").hasAuthority("ROLE_ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
