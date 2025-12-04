package com.example.bankcards.controller;

import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.dto.user.UserRegDTO;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Контроллер для работы с пользователями (регистрация, добавление роли пользователя)
 */

@RestController
@RequestMapping("/api/users")
@Tag(name = "Контроллер пользователей", description = "Позволяет проводить операции с пользователями")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/register")
    @Operation(
            summary = "Регистрация пользователя",
            description = "Обработчик регистрации"
    )
    public ResponseEntity<String> addUser(@RequestBody UserRegDTO userRegDTO)
    {
        userService.registerUser(userRegDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body("Success");
    }

    @PutMapping("/edit_rights")
    @Operation(
            summary = "Добавление роли пользователя",
            description = "Добавляет роль пользователю (только для администраторов)"
    )
    public ResponseEntity<String> addRoleToUser(@RequestBody UserDto userDTO){
        userService.addRole(userDTO);
        return ResponseEntity.status(HttpStatus.OK).body("Success");
    }

    @GetMapping("/getuser")
    @Operation(
            summary = "Вывод UUID пользователя по его логину",
            description = "Позволяет получить идентификатор пользователя по его логину (функция для вывода UUID)"
    )
    public UUID getUserCard(@Parameter(description = "login") @RequestParam String login)
    {
        return userService.getUserId(login);
    }
}
