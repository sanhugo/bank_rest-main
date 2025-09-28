package com.example.bankcards.service;

import com.example.bankcards.entity.Role;
import com.example.bankcards.repository.RoleRepo;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepo roleRepo;
    public Role getUserRole() {
        return roleRepo.findByName("ROLE_USER").get();
    }

    public Role findRole(@NotNull String role) {
        return roleRepo.findByName(role).get();
    }

    public void addRole(@NotNull String role) {
        Role r = new Role();
        r.setName(role);
        roleRepo.save(r);
    }
}
