package com.example.bankcards.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * DTO с информацией для генерации JWT-токена
 */

@AllArgsConstructor
@Schema(description = "Класс для генерации токена пользователя")
@Getter
@Setter
public class UserJWTDTO {
    @NotBlank
    private String login;
    @NotNull
    @NotEmpty
    private Set<String> roles;
}
