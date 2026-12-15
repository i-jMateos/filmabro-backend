package com.filmabro.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lo que manda la app para registrarse (el JSON del body).
// Las anotaciones son las reglas; @Valid en el controlador las comprueba
// y, si alguna falla, Spring responde 400 sin llegar a tu codigo.
public record RegisterRequest(
        @NotBlank @Email String email,          // tiene que parecer un email
        @NotBlank @Size(min = 8) String password, // minimo 8 caracteres
        @NotBlank String displayName             // el nombre que veran los demas
) {
}
