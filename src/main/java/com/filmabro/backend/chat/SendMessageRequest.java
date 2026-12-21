package com.filmabro.backend.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lo que manda la app para enviar un mensaje: solo el texto.
// La mision sale de la URL y quien lo envia, del token.
public record SendMessageRequest(@NotBlank @Size(max = 1000) String text) {
}
