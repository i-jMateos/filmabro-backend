package com.filmabro.backend.mission;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

// Lo que la app manda en el cuerpo de POST /missions para crear una misión.
// No trae id, requesterId, status ni fechas de creación: eso lo pone el backend.
public record CreateMissionRequest(
        @NotNull MissionType type,
        @NotBlank String title,
        @NotBlank String missionDescription,
        @NotNull @Valid LocationRequest location,
        @NotNull @Positive BigDecimal reward,
        BigDecimal productBudget,
        Instant deadline,
        Instant cancelUntil,
        MissionUrgency urgency,
        MediaRequest mediaRequirements
) {
    public record LocationRequest(double latitude, double longitude, String label) {}

    public record MediaRequest(boolean requiresPhoto, boolean requiresVideo, boolean requiresVideoCall) {}
}
