package com.filmabro.backend.mission;

// Estados de una mision y la MAQUINA DE ESTADOS: que cambios estan permitidos.
// Todas las reglas viven aqui, en un solo sitio. El controlador pregunta
// canTransitionTo(...) antes de cambiar nada; si es false, responde 409.
//
//   PUBLISHED -> ACCEPTED -> IN_PROGRESS -> WAITING_FOR_CONFIRMATION -> COMPLETED
//   PUBLISHED -> CANCELLED / EXPIRED
//   ACCEPTED  -> PUBLISHED (el Bro se echa atras) / CANCELLED
//   IN_PROGRESS -> CANCELLED
//   COMPLETED, CANCELLED, EXPIRED: finales, ya no cambian.
public enum MissionStatus {
    PUBLISHED,
    ACCEPTED,
    IN_PROGRESS,
    WAITING_FOR_CONFIRMATION,
    COMPLETED,
    CANCELLED,
    EXPIRED;

    // ¿Se puede pasar de este estado a "next"?
    public boolean canTransitionTo(MissionStatus next) {
        return switch (this) {
            case PUBLISHED -> next == ACCEPTED || next == CANCELLED || next == EXPIRED;
            case ACCEPTED -> next == IN_PROGRESS || next == PUBLISHED || next == CANCELLED;
            case IN_PROGRESS -> next == WAITING_FOR_CONFIRMATION || next == CANCELLED;
            case WAITING_FOR_CONFIRMATION -> next == COMPLETED;
            case COMPLETED, CANCELLED, EXPIRED -> false;
        };
    }
}
