package com.filmabro.backend.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

// Reglas de seguridad propias del backend.
// Sustituyen a las de "fábrica" de Spring Security, que bloqueaban TODO.
@Configuration
public class SecurityConfig {

    // Spring copia aqui el valor de filmabro.jwt.secret de application.yml.
    @Value("${filmabro.jwt.secret}")
    private String jwtSecret;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Registrarse y entrar tienen que ser publicos: aun no tienes token.
                .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login").permitAll()
                // Ver misiones (lista y detalle) es público: la app las
                // enseña en Inicio y en el mapa sin pedir contraseña.
                // El chat NO es publico. Va ANTES de la regla de abajo porque
                // Spring mira las reglas en orden y "/missions/**" tambien
                // encajaria con "/missions/{id}/messages".
                .requestMatchers("/missions/*/messages").authenticated()
                .requestMatchers(HttpMethod.GET, "/missions", "/missions/**").permitAll()
                // Perfil publico (nombre) de un usuario: sin email ni nada privado.
                .requestMatchers(HttpMethod.GET, "/users/*").permitAll()
                // Fotos del chat: publicas, pero con nombre UUID imposible de adivinar.
                .requestMatchers(HttpMethod.GET, "/files/*").permitAll()
                // Crear, aceptar, empezar, terminar, confirmar y cancelar
                // ya NO son publicos: caen en "anyRequest().authenticated()"
                // y necesitan token. Asi el backend sabe quien eres.
                // Cuando algo falla (p. ej. un 400 por datos mal puestos),
                // Spring reenvia internamente a /error para escribir la
                // respuesta. Si /error pidiera token, ese 400 saldria como 401.
                .requestMatchers("/error").permitAll()
                // Todo lo demás (p. ej. GET /auth/me) necesita token.
                .anyRequest().authenticated()
            )
            // Lo protegido se entra con un token JWT en la cabecera
            // "Authorization: Bearer <token>". Spring lo comprueba solo
            // con el JwtDecoder de abajo; si falta o es falso -> 401.
            .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
            // Sin sesiones: el backend no recuerda a nadie entre peticiones.
            // Cada peticion trae su token y con eso basta (la pulsera).
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // CSRF protege a webs que usan cookies en el navegador. La app del
            // movil no usa cookies, asi que en una API como esta se desactiva.
            .csrf(csrf -> csrf.disable());
        return http.build();
    }

    // La "picadora" de contrasenas. BCrypt convierte "hola1234" en algo como
    // "$2a$10$Xk..." y no se puede volver atras. Al hacer login, se pica la
    // contrasena que escribes y se compara con la guardada.
    // @Bean -> Spring crea UNA y se la da a quien la pida (AuthController).
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // La clave secreta en el formato que entiende Java (HMAC-SHA256).
    private SecretKey jwtKey() {
        return new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    // El "sello" que FABRICA tokens. Lo usa AuthController en el login.
    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey()));
    }

    // El "lector" que COMPRUEBA tokens en cada peticion protegida:
    // que la firma sea nuestra y que no haya caducado.
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(jwtKey()).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
