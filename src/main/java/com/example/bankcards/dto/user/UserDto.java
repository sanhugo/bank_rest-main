package com.example.bankcards.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for {@link com.example.bankcards.entity.User}
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Schema(description = "UUID пользователя")
public class UserDto {
    @NotNull
    @Schema(description = "Идентификатор пользователя")
    private String login;
    @NotNull
    @Schema(description = "Новая роль")
    private String role;
}