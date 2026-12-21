package com.filmabro.backend.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    // SELECT * FROM messages WHERE mission_id = ? ORDER BY created_at ASC
    // (Spring Data escribe la SQL leyendo el nombre del metodo.)
    List<Message> findByMissionIdOrderByCreatedAtAsc(UUID missionId);

    // El ULTIMO mensaje de cada chat en el que participa este usuario
    // (como quien publico la mision o como su Bro).
    // Esta consulta es demasiado especial para el nombre del metodo, asi que
    // se escribe a mano en JPQL: parecido a SQL, pero con clases (Message,
    // Mission) y atributos de Java en vez de tablas y columnas.
    @Query("""
            select m from Message m
            where m.missionId in (
                select mi.id from Mission mi
                where mi.broId is not null
                  and (mi.requesterId = :userId or mi.broId = :userId))
              and m.createdAt = (
                select max(m2.createdAt) from Message m2
                where m2.missionId = m.missionId)
            """)
    List<Message> findLatestPerChat(@Param("userId") UUID userId);
}
