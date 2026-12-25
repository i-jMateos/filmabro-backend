package com.filmabro.backend.chat;

import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// GET /files/<nombre>  ->  descarga una foto subida al chat.
// Es publico (la app la enseña con AsyncImage, que no manda token), pero
// el nombre es un UUID aleatorio imposible de adivinar: solo la ve quien
// tiene el enlace, y el enlace solo lo reciben los dos del chat.
@RestController
public class FileController {

    private final PhotoStorage photoStorage;

    public FileController(PhotoStorage photoStorage) {
        this.photoStorage = photoStorage;
    }

    @GetMapping("/files/{name}")
    public ResponseEntity<Resource> getFile(@PathVariable String name) {
        return photoStorage.find(name)
                .map(path -> ResponseEntity.ok()
                        .contentType(name.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG)
                        .<Resource>body(new PathResource(path)))
                .orElse(ResponseEntity.notFound().build());
    }
}
