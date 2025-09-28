package com.example.bankcards.util;

import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.dto.user.UserRegDTO;
import com.example.bankcards.entity.Role;
import com.example.bankcards.repository.RoleRepo;
import com.example.bankcards.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepo roleRepo;
    private final UserService userService;

    public DataInitializer(RoleRepo roleRepo, UserService userService) {
        this.roleRepo = roleRepo;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        // создаём роли
        if (!roleRepo.existsByName("ROLE_USER")) {
            Role user = new Role();
            user.setName("ROLE_USER");
            roleRepo.save(user);
        }
        if (!roleRepo.existsByName("ROLE_ADMIN")) {
            Role admin = new Role();
            admin.setName("ROLE_ADMIN");
            roleRepo.save(admin);
        }
        // создаём админа
        if (!userService.searchUsername("admin")) {
            UserRegDTO urd = new UserRegDTO("admin", "admin1234");
            userService.registerUser(urd);
            userService.addRole(new UserDto("admin","ROLE_ADMIN"));
        }
    }
}

