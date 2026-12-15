package com.filmabro.backend.mission;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

@RestController

@RequestMapping("/missions")
public class MissionController {

    private final MissionRepository missionRepository;

    // Ya no hay usuarios fijos: quien hace cada peticion sale de su token
    // (ver userId(jwt) al final del archivo).

    // Spring ve que necesitamos un MissionRepository y nos lo pasa solo
    // (es el objeto que genera al arrancar, el que ya hablamos).
    public MissionController(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    // GET /missions  ->  la app pide la lista de todas las misiones.
    @GetMapping
    public List<Mission> getMissions() {
        return missionRepository.findAll();
    }

    // GET /missions/{id}  ->  la app pulsa una mision y pide sus datos.
    @GetMapping("/{id}")
    public ResponseEntity<Mission> getMission(@PathVariable UUID id) {
        return missionRepository.findById(id)   // <- AQUI va el breakpoint
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /missions  ->  la app crea una mision nueva y se guarda en Postgres.
    @PostMapping
    public ResponseEntity<Mission> createMission(@Valid @RequestBody CreateMissionRequest request,
                                                 @AuthenticationPrincipal Jwt jwt) {
        MissionLocation location = new MissionLocation(
                request.location().latitude(), request.location().longitude());
        location.setLabel(request.location().label());

        // El constructor de 6 parametros (linea 74 de Mission.java).
        // Quien la pide es quien manda la peticion (el id de su token).
        Mission mission = new Mission(userId(jwt), request.type(), request.title(),
                request.missionDescription(), location, request.reward());

        // Los campos opcionales, solo si la app los manda.
        mission.setProductBudget(request.productBudget());
        mission.setDeadline(request.deadline());
        mission.setCancelUntil(request.cancelUntil());
        if (request.urgency() != null) {
            mission.setUrgency(request.urgency());
        }
        if (request.mediaRequirements() != null) {
            MediaRequirements media = new MediaRequirements();
            media.setRequiresPhoto(request.mediaRequirements().requiresPhoto());
            media.setRequiresVideo(request.mediaRequirements().requiresVideo());
            media.setRequiresVideoCall(request.mediaRequirements().requiresVideoCall());
            mission.setMediaRequirements(media);
        }

        // save -> Hibernate hace el INSERT y rellena el id.
        Mission saved = missionRepository.save(mission);
        return ResponseEntity.created(URI.create("/missions/" + saved.getId())).body(saved);
    }

    // ---- Cambios de estado (maquina de estados en MissionStatus.java) ----
    // Cada cambio comprueba, en este orden:
    //   1. ¿existe la mision?                      no -> 404
    //   2. ¿te toca a ti hacer esto? (tu rol)       no -> 403
    //   3. ¿lo permite la maquina de estados?       no -> 409

    // POST /missions/{id}/accept  ->  un Bro acepta la mision.
    // Cualquiera MENOS quien la publico (no puedes aceptar tu propia mision).
    @PostMapping("/{id}/accept")
    public ResponseEntity<Mission> acceptMission(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        UUID me = userId(jwt);
        return changeStatus(id, MissionStatus.ACCEPTED,
                mission -> !me.equals(mission.getRequesterId()),
                mission -> mission.setBroId(me));
    }

    // POST /missions/{id}/start  ->  el Bro empieza la mision. Solo el Bro.
    @PostMapping("/{id}/start")
    public ResponseEntity<Mission> startMission(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        UUID me = userId(jwt);
        return changeStatus(id, MissionStatus.IN_PROGRESS,
                mission -> me.equals(mission.getBroId()),
                mission -> { });
    }

    // POST /missions/{id}/finish  ->  el Bro la da por hecha. Solo el Bro.
    @PostMapping("/{id}/finish")
    public ResponseEntity<Mission> finishMission(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        UUID me = userId(jwt);
        return changeStatus(id, MissionStatus.WAITING_FOR_CONFIRMATION,
                mission -> me.equals(mission.getBroId()),
                mission -> { });
    }

    // POST /missions/{id}/confirm  ->  quien la pidio confirma. Solo quien la pidio.
    @PostMapping("/{id}/confirm")
    public ResponseEntity<Mission> confirmMission(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        UUID me = userId(jwt);
        return changeStatus(id, MissionStatus.COMPLETED,
                mission -> me.equals(mission.getRequesterId()),
                mission -> { });
    }

    // POST /missions/{id}/cancel-acceptance  ->  el Bro se echa atras. Solo el Bro,
    // y solo antes de la hora limite que puso quien la publico (si no, 409).
    @PostMapping("/{id}/cancel-acceptance")
    public ResponseEntity<Mission> cancelAcceptance(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        UUID me = userId(jwt);
        return missionRepository.findById(id)
                .map(mission -> {
                    if (!me.equals(mission.getBroId())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).<Mission>build();   // 403
                    }
                    boolean isLate = mission.getCancelUntil() != null
                            && Instant.now().isAfter(mission.getCancelUntil());
                    if (isLate) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).<Mission>build();    // 409
                    }
                    return changeStatus(mission, MissionStatus.PUBLISHED, m -> m.setBroId(null));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Busca la mision y la cambia de estado si te toca y si la maquina lo permite.
    // "allowed": ¿puede ESTE usuario hacer este cambio? (su rol)
    // "beforeSave": cambios extra de cada caso (p. ej. poner el Bro).
    private ResponseEntity<Mission> changeStatus(UUID id, MissionStatus next,
                                                 Predicate<Mission> allowed,
                                                 Consumer<Mission> beforeSave) {
        return missionRepository.findById(id)
                .map(mission -> allowed.test(mission)
                        ? changeStatus(mission, next, beforeSave)
                        : ResponseEntity.status(HttpStatus.FORBIDDEN).<Mission>build())   // 403
                .orElse(ResponseEntity.notFound().build());                                // 404
    }

    private ResponseEntity<Mission> changeStatus(Mission mission, MissionStatus next, Consumer<Mission> beforeSave) {
        if (!mission.getStatus().canTransitionTo(next)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();   // 409: rechazado
        }
        beforeSave.accept(mission);
        mission.setStatus(next);
        mission.setUpdatedAt(Instant.now());
        // save -> como la mision ya existe, Hibernate hace un UPDATE.
        return ResponseEntity.ok(missionRepository.save(mission));
    }

    // El id del usuario que hace la peticion. Spring Security ya ha
    // comprobado el token antes de llegar aqui; el "subject" es su id.
    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
