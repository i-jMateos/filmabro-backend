package com.filmabro.backend.user;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

// Perfil PUBLICO de un usuario: lo que los demas pueden ver de ti
// (p. ej. quien publica una mision ve el nombre de su Bro).
@RestController
@RequestMapping("/users")
public class UserController {

    // Solo lo que se puede ensenar a cualquiera: sin email, sin hash.
    public record PublicUserResponse(UUID id, String displayName, double rating, int missionsCompleted) {
    }

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // GET /users/{id}  ->  nombre y datos publicos. 404 si no existe.
    @GetMapping("/{id}")
    public ResponseEntity<PublicUserResponse> getUser(@PathVariable UUID id) {
        // SELECT * FROM users WHERE id = ?
        return userRepository.findById(id)
                .map(user -> ResponseEntity.ok(new PublicUserResponse(
                        user.getId(), user.getDisplayName(), user.getRating(), user.getMissionsCompleted())))
                .orElse(ResponseEntity.notFound().build());
    }
}
