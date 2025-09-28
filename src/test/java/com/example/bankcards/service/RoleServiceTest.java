package com.example.bankcards.service;

import com.example.bankcards.entity.Role;
import com.example.bankcards.repository.RoleRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoleServiceTest {

    private RoleRepo roleRepo;
    private RoleService roleService;

    @BeforeEach
    void setUp() {
        roleRepo = mock(RoleRepo.class);
        roleService = new RoleService(roleRepo);
    }

    // ========================================
    // getUserRole
    // ========================================
    @Test
    void getUserRole_success() {
        Role userRole = new Role();
        userRole.setName("ROLE_USER");
        when(roleRepo.findByName("ROLE_USER")).thenReturn(Optional.of(userRole));

        Role result = roleService.getUserRole();

        assertEquals("ROLE_USER", result.getName());
        verify(roleRepo).findByName("ROLE_USER");
    }

    @Test
    void getUserRole_notFound_throwsException() {
        when(roleRepo.findByName("ROLE_USER")).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class, () -> roleService.getUserRole());
    }

    // ========================================
    // findRole
    // ========================================
    @Test
    void findRole_success() {
        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        when(roleRepo.findByName("ROLE_ADMIN")).thenReturn(Optional.of(adminRole));

        Role result = roleService.findRole("ROLE_ADMIN");

        assertEquals("ROLE_ADMIN", result.getName());
        verify(roleRepo).findByName("ROLE_ADMIN");
    }

    @Test
    void findRole_notFound_throwsException() {
        when(roleRepo.findByName("ROLE_ADMIN")).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class, () -> roleService.findRole("ROLE_ADMIN"));
    }

    // ========================================
    // addRole
    // ========================================
    @Test
    void addRole_success() {
        String roleName = "ROLE_NEW";
        roleService.addRole(roleName);

        ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
        verify(roleRepo).save(captor.capture());
        Role savedRole = captor.getValue();

        assertEquals(roleName, savedRole.getName());
    }
}

