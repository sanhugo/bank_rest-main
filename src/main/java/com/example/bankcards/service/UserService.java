package com.example.bankcards.service;

import com.example.bankcards.dto.user.UserDto;
import com.example.bankcards.dto.user.UserRegDTO;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.exceptions.InvalidDataException;
import com.example.bankcards.exception.exceptions.UserAlreadyExistsException;
import com.example.bankcards.exception.exceptions.UserNotFoundException;
import com.example.bankcards.repository.UserRepo;
//import com.example.bankcards.util.PasswordEncoder;
import com.example.bankcards.security.PasswordEncoder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepo userRepo;
    private final RoleService rs;
    private final PasswordEncoder pe;

    public void registerUser(@Valid UserRegDTO userRegDTO) {
        if (userRepo.existsByLogin(userRegDTO.getLogin()))
        {
            throw new UserAlreadyExistsException("Такой пользователь есть в базе");
        }
        if (userRegDTO.getPassword().isBlank())
        {
            throw new InvalidDataException("Пустой пароль недопустим");
        }
        User u =  new User();
        u.setLogin(userRegDTO.getLogin());
        u.setPassword(pe.encoder().encode(userRegDTO.getPassword()));
        u.setRoles(List.of(rs.getUserRole()));
        userRepo.save(u);
    }
    @Transactional
    public void addRole(@Valid UserDto userDTO) {
        Optional<User> u = userRepo.findByLogin(userDTO.getLogin());
        if (u.isPresent()) {
            User t = u.get();
            Collection<Role> r = t.getRoles();
            r.add(rs.findRole(userDTO.getRole()));
            t.setRoles(r);
            userRepo.save(t);
        }
    }
    public UUID getUserId(@Valid String login) {
        return userRepo.getUserByLogin(login);
    }

    @Override
    public UserDetails loadUserByUsername(String username){
        User u = userRepo.findByLogin(username).orElseThrow(()-> new UsernameNotFoundException(
                String.format("Пользователь %s не найден", username)
        ));
        return new org.springframework.security.core.userdetails.User(
                u.getLogin(),
                u.getPassword(),
                u.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .toList()
        );
    }

    public boolean searchUsername(String username) {
        return userRepo.findByLogin(username).isPresent();
    }
    public Set<String> findRolesByLogin(String login)
    {
        return userRepo.findRolesByLogin(login);
    }

    public User findUser(String login) {
        Optional<User> u = userRepo.findByLogin(login);
        if (u.isPresent())
        {
            return u.get();
        }
        else throw new UserNotFoundException("Пользователь не найден");
    }
}
