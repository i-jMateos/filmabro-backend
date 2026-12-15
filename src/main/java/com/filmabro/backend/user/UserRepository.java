package com.filmabro.backend.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    // Spring Data lee el NOMBRE del metodo y escribe la SQL solo:
    // existsByEmail -> SELECT ... FROM users WHERE email = ? (¿hay alguno?)
    boolean existsByEmail(String email);

    // findByEmail -> SELECT * FROM users WHERE email = ?  (lo usara el login)
    Optional<User> findByEmail(String email);
}