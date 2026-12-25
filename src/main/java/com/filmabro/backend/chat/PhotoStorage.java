package com.filmabro.backend.chat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

// Guarda las fotos en una carpeta del disco (uploads/).
// En la base de datos solo se guarda la DIRECCION de la foto, no la foto:
// las bases de datos no estan pensadas para archivos grandes.
// En produccion, esta clase se cambiaria por un almacenamiento en la nube
// (tipo Amazon S3) sin tocar el resto del codigo.
@Component
public class PhotoStorage {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");
    // Nombre valido: un UUID + .jpg/.png. Impide pedir "../../algo" (path traversal).
    private static final Pattern SAFE_NAME = Pattern.compile("^[a-f0-9-]{36}\\.(jpg|png)$");

    private final Path folder;

    public PhotoStorage(@Value("${filmabro.uploads.dir:uploads}") String dir) throws IOException {
        this.folder = Path.of(dir).toAbsolutePath();
        Files.createDirectories(folder);
    }

    static boolean isAllowedType(String contentType) {
        return contentType != null && ALLOWED_TYPES.contains(contentType);
    }

    // Guarda el archivo con un nombre aleatorio y devuelve "/files/<nombre>".
    public String save(MultipartFile file) throws IOException {
        String extension = "image/png".equals(file.getContentType()) ? ".png" : ".jpg";
        String name = UUID.randomUUID() + extension;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, folder.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        }
        return "/files/" + name;
    }

    // Busca una foto por su nombre. Vacio si el nombre no es valido o no existe.
    public Optional<Path> find(String name) {
        if (!SAFE_NAME.matcher(name).matches()) {
            return Optional.empty();
        }
        Path path = folder.resolve(name);
        return Files.exists(path) ? Optional.of(path) : Optional.empty();
    }
}
