package com.filmabro.backend.auth;

import com.filmabro.backend.user.User;

import java.util.UUID;

// Lo que el backend DEVUELVE de un usuario. Solo lo que la app necesita:
// nunca la contrasena ni su hash.
public record UserResponse(UUID id, String email, String displayName) {

    static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName());
    }
}
