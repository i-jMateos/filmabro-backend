package com.filmabro.backend.auth;

import com.filmabro.backend.user.User;
import com.filmabro.backend.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

// Registro (y mas adelante login). Todas sus rutas empiezan por /auth.
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long daysValid;

    // Spring le pasa el repositorio, la picadora de contrasenas y el sello
    // de tokens (los @Bean de SecurityConfig) al crear el controlador.
    // daysValid sale de filmabro.jwt.days-valid en application.yml.
    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtEncoder jwtEncoder,
                          @Value("${filmabro.jwt.days-valid}") long daysValid) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.daysValid = daysValid;
    }

    // POST /auth/register  ->  crea una cuenta.
    // 201 con el usuario creado, 409 si el email ya existe, 400 si faltan datos.
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        // "Jordi@Gmail.com " y "jordi@gmail.com" son el mismo email.
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();   // 409: ya existe
        }

        User user = new User(request.displayName().trim());
        user.setEmail(email);
        // Se guarda el HASH, no la contrasena.
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        // Usuario nuevo -> Hibernate hace un INSERT en la tabla users.
        User saved = userRepository.save(user);

        return ResponseEntity
                .created(URI.create("/users/" + saved.getId()))
                .body(UserResponse.from(saved));
    }

    // POST /auth/login  ->  comprueba email + contrasena y da un token.
    // 200 con { token, user }, 401 si el email no existe o la contrasena no coincide.
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // SELECT * FROM users WHERE email = ?
        User user = userRepository.findByEmail(email).orElse(null);

        // matches() pica la contrasena escrita y la compara con el hash guardado.
        // Mismo 401 si falla el email o la contrasena: asi nadie puede
        // averiguar que emails estan registrados probando.
        if (user == null || user.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(new LoginResponse(createToken(user), UserResponse.from(user)));
    }

    // GET /auth/me  ->  "¿quien soy?". Necesita token (no esta en permitAll).
    // Spring ya ha comprobado el token antes de llegar aqui y nos lo pasa
    // en "jwt". El "subject" del token es el id del usuario.
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(UserResponse.from(user)))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    // Fabrica el token: quien eres (subject = tu id), cuando se hizo y
    // cuando caduca. Va FIRMADO con la clave secreta: si alguien lo cambia,
    // la firma deja de cuadrar y el backend lo rechaza.
    private String createToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("filmabro")
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofDays(daysValid)))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
