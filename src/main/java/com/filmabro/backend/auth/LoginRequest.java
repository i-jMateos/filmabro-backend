package com.filmabro.backend.auth;

import jakarta.validation.constraints.NotBlank;

// Lo que manda la app para entrar: email y contrasena.
public record LoginRequest(@NotBlank String email, @NotBlank String password) {
}
