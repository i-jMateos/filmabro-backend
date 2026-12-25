package com.filmabro.backend.chat;

import com.filmabro.backend.mission.Mission;
import com.filmabro.backend.mission.MissionRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;
import java.util.UUID;

// Chat de una mision: solo entre quien la publico y su Bro.
// La app pregunta cada pocos segundos (GET) si hay mensajes nuevos.
@RestController
@RequestMapping("/missions/{missionId}/messages")
public class MessageController {

    private final MessageRepository messageRepository;
    private final MissionRepository missionRepository;
    private final PhotoStorage photoStorage;

    public MessageController(MessageRepository messageRepository, MissionRepository missionRepository,
                             PhotoStorage photoStorage) {
        this.messageRepository = messageRepository;
        this.missionRepository = missionRepository;
        this.photoStorage = photoStorage;
    }

    // GET /missions/{missionId}/messages  ->  la conversacion, de mas antiguo a mas nuevo.
    // 404 si la mision no existe, 403 si no eres de la conversacion.
    @GetMapping
    public ResponseEntity<List<Message>> getMessages(@PathVariable UUID missionId,
                                                     @AuthenticationPrincipal Jwt jwt) {
        Mission mission = missionRepository.findById(missionId).orElse(null);
        if (mission == null) {
            return ResponseEntity.notFound().build();
        }
        if (!isParticipant(mission, userId(jwt))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(messageRepository.findByMissionIdOrderByCreatedAtAsc(missionId));
    }

    // POST /missions/{missionId}/messages  ->  envia un mensaje. 201 con el mensaje guardado.
    @PostMapping
    public ResponseEntity<Message> sendMessage(@PathVariable UUID missionId,
                                               @Valid @RequestBody SendMessageRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        Mission mission = missionRepository.findById(missionId).orElse(null);
        if (mission == null) {
            return ResponseEntity.notFound().build();
        }
        UUID me = userId(jwt);
        if (!isParticipant(mission, me)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        // INSERT en la tabla messages.
        Message saved = messageRepository.save(new Message(missionId, me, request.text().trim()));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // POST /missions/{missionId}/messages/photo  ->  envia una FOTO al chat.
    // La app la manda como "multipart/form-data" (un formulario con archivo),
    // en el campo "file". Opcional: "caption" (texto que acompana a la foto).
    // 201 con el mensaje guardado (con imageUrl). 400 si no es una imagen.
    @PostMapping("/photo")
    public ResponseEntity<Message> sendPhoto(@PathVariable UUID missionId,
                                             @RequestParam("file") MultipartFile file,
                                             @RequestParam(value = "caption", required = false) String caption,
                                             @AuthenticationPrincipal Jwt jwt) throws IOException {
        Mission mission = missionRepository.findById(missionId).orElse(null);
        if (mission == null) {
            return ResponseEntity.notFound().build();
        }
        UUID me = userId(jwt);
        if (!isParticipant(mission, me)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (file.isEmpty() || !PhotoStorage.isAllowedType(file.getContentType())) {
            return ResponseEntity.badRequest().build();
        }
        // 1. Guarda el archivo en la carpeta uploads/ y devuelve su direccion.
        String imageUrl = photoStorage.save(file);
        // 2. Guarda el mensaje en Postgres con esa direccion (no la foto entera).
        String text = caption == null ? "" : caption.trim();
        Message message = new Message(missionId, me, text);
        message.setImageUrl(imageUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(messageRepository.save(message));
    }

    // Solo hay chat cuando la mision ya tiene Bro, y solo para esas dos personas.
    private static boolean isParticipant(Mission mission, UUID userId) {
        return mission.getBroId() != null
                && (userId.equals(mission.getRequesterId()) || userId.equals(mission.getBroId()));
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
