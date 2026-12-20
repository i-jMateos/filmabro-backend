package com.filmabro.backend.chat;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// Resumen de TUS chats, para que la app sepa si hay mensajes sin leer
// sin tener que abrir cada conversacion.
@RestController
public class ChatController {

    private final MessageRepository messageRepository;

    public ChatController(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    // GET /me/chats  ->  el ultimo mensaje de cada chat tuyo. Necesita token.
    @GetMapping("/me/chats")
    public List<Message> myChats(@AuthenticationPrincipal Jwt jwt) {
        return messageRepository.findLatestPerChat(UUID.fromString(jwt.getSubject()));
    }
}
