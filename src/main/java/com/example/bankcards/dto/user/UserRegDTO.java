package com.example.bankcards.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for {@link com.example.bankcards.entity.User}
 */
@AllArgsConstructor
@Getter
@NoArgsConstructor
@Setter
@Schema(description = "Данные для входа пользователя")
public class UserRegDTO{
    @NotBlank
    @Schema(description = "Логин пользователя")
    private String login;
    @NotBlank
    @Schema(description = "Пароль пользователя")
    private String password;
}