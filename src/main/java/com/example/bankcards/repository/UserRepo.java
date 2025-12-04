package com.example.bankcards.repository;

import com.example.bankcards.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Репозиторий пользователей
 */
@Repository
public interface UserRepo extends JpaRepository<User,Long> {
    boolean existsByLogin(String login);

    @Query("select u.publicId from User u where u.login=:login")
    UUID getUserByLogin(@Param("login") String login);
    @Query("SELECT u FROM User u JOIN FETCH u.roles where u.login=:login")
    Optional<User> findByLogin(@Param("login") String login);

    @Query("select r.name from User u join u.roles r where u.login = :login")
    Set<String> findRolesByLogin(@Param("login") String login);
}
