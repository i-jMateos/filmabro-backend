package com.filmabro.backend.auth;

// Lo que devuelve el login: el token (la "pulsera") y quien eres.
public record LoginResponse(String token, UserResponse user) {
}
