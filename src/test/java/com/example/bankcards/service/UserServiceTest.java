package com.example.bankcards.service;

import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.dto.user.UserRegDTO;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.exceptions.InvalidDataException;
import com.example.bankcards.exception.exceptions.UserAlreadyExistsException;
import com.example.bankcards.exception.exceptions.UserNotFoundException;
import com.example.bankcards.repository.UserRepo;
import com.example.bankcards.security.PasswordEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepo userRepo;
    private RoleService roleService;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserRepo.class);
        roleService = mock(RoleService.class);
        passwordEncoder = new PasswordEncoder();
        userService = new UserService(userRepo, roleService, passwordEncoder);
    }

    // ========================================
    // registerUser
    // ========================================
    @Test
    void registerUser_success() {
        // Данные для регистрации
        UserRegDTO dto = new UserRegDTO();
        dto.setLogin("login");
        dto.setPassword("password");

        // Моки
        when(userRepo.existsByLogin("login")).thenReturn(false);

        Role userRole = new Role();
        userRole.setName("USER");
        when(roleService.getUserRole()).thenReturn(userRole);

        // Вызов метода
        userService.registerUser(dto);

        // Проверка сохранённого пользователя
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepo).save(captor.capture());
        User savedUser = captor.getValue();

        assertEquals("login", savedUser.getLogin());

        // Проверяем, что пароль был захеширован
        BCryptPasswordEncoder encoder = passwordEncoder.encoder();
        assertTrue(encoder.matches("password", savedUser.getPassword()));

        // Проверяем роли
        assertEquals(1, savedUser.getRoles().size());
        assertTrue(savedUser.getRoles().stream().anyMatch(r -> r.getName().equals("USER")));
    }

    @Test
    void registerUser_userAlreadyExists() {
        UserRegDTO dto = new UserRegDTO();
        dto.setLogin("login");
        dto.setPassword("password");

        when(userRepo.existsByLogin("login")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userService.registerUser(dto));
    }

    @Test
    void registerUser_blankPassword() {
        UserRegDTO dto = new UserRegDTO();
        dto.setLogin("login");
        dto.setPassword("");

        when(userRepo.existsByLogin("login")).thenReturn(false);

        assertThrows(InvalidDataException.class, () -> userService.registerUser(dto));
    }

    // ========================================
    // addRole
    // ========================================
    @Test
    void addRole_userExists() {
        UserDto dto = new UserDto();
        dto.setLogin("login");
        dto.setRole("ADMIN");

        User user = new User();
        user.setRoles(new HashSet<>());

        when(userRepo.findByLogin("login")).thenReturn(Optional.of(user));
        Role role = new Role();
        role.setName("ADMIN");
        when(roleService.findRole("ADMIN")).thenReturn(role);

        userService.addRole(dto);

        assertEquals(1, user.getRoles().size());
        assertTrue(user.getRoles().stream().anyMatch(r -> r.getName().equals("ADMIN")));
        verify(userRepo).save(user);
    }

    @Test
    void addRole_userNotFound() {
        UserDto dto = new UserDto();
        dto.setLogin("login");
        dto.setRole("ADMIN");

        when(userRepo.findByLogin("login")).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> userService.addRole(dto));
        verify(userRepo, never()).save(any());
    }

    // ========================================
    // getUserId
    // ========================================
    @Test
    void getUserId_returnsUUID() {
        UUID uuid = UUID.randomUUID();
        when(userRepo.getUserByLogin("login")).thenReturn(uuid);

        UUID result = userService.getUserId("login");
        assertEquals(uuid, result);
    }

    // ========================================
    // loadUserByUsername
    // ========================================
    @Test
    void loadUserByUsername_success() {
        User user = new User();
        user.setLogin("login");
        user.setPassword("pass");
        Role role = new Role();
        role.setName("USER");
        user.setRoles(Set.of(role));

        when(userRepo.findByLogin("login")).thenReturn(Optional.of(user));

        UserDetails ud = userService.loadUserByUsername("login");

        assertEquals("login", ud.getUsername());
        assertEquals("pass", ud.getPassword());
        assertTrue(ud.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("USER")));
    }

    @Test
    void loadUserByUsername_notFound() {
        when(userRepo.findByLogin("login")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("login"));
    }

    @Test
    void loadUserByUsername_multipleRoles() {
        User user = new User();
        user.setLogin("login");
        user.setPassword("pass");

        Role roleUser = new Role();
        roleUser.setName("USER");

        Role roleAdmin = new Role();
        roleAdmin.setName("ADMIN");

        user.setRoles(new HashSet<>(Set.of(roleUser, roleAdmin)));

        when(userRepo.findByLogin("login")).thenReturn(Optional.of(user));

        UserDetails ud = userService.loadUserByUsername("login");

        assertEquals("login", ud.getUsername());
        assertEquals("pass", ud.getPassword());

        Set<String> authorities = new HashSet<>();
        ud.getAuthorities().forEach(a -> authorities.add(a.getAuthority()));

        assertTrue(authorities.contains("USER"));
        assertTrue(authorities.contains("ADMIN"));
        assertEquals(2, authorities.size());
    }

    // ========================================
    // searchUsername
    // ========================================
    @Test
    void searchUsername_exists() {
        when(userRepo.findByLogin("login")).thenReturn(Optional.of(new User()));
        assertTrue(userService.searchUsername("login"));
    }

    @Test
    void searchUsername_notExists() {
        when(userRepo.findByLogin("alexandr")).thenReturn(Optional.empty());
        assertFalse(userService.searchUsername("alexandr"));
    }

    // ========================================
    // findRolesByLogin
    // ========================================
    @Test
    void findRolesByLogin_returnsSet() {
        Set<String> roles = Set.of("USER", "ADMIN");
        when(userRepo.findRolesByLogin("login")).thenReturn(roles);

        Set<String> result = userService.findRolesByLogin("login");
        assertEquals(roles, result);
    }

    // ========================================
    // findUser
    // ========================================
    @Test
    void findUser_exists() {
        User user = new User();
        when(userRepo.findByLogin("login")).thenReturn(Optional.of(user));

        User result = userService.findUser("login");
        assertEquals(user, result);
    }

    @Test
    void findUser_notExists() {
        when(userRepo.findByLogin("login")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findUser("login"));
    }
}
