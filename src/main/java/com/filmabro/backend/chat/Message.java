package com.filmabro.backend.chat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

// Un mensaje del chat de una mision. Tabla "messages".
// El indice por mission_id hace rapido "dame los mensajes de esta mision".
@Entity
@Table(name = "messages", indexes = @Index(name = "idx_messages_mission", columnList = "mission_id, created_at"))
public class Message {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID missionId;

    // Quien lo envia: sale del token, nunca de la app.
    @Column(nullable = false)
    private UUID senderId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(nullable = false)
    private Instant createdAt;

    // Si el mensaje es una foto: su direccion para descargarla
    // ("/files/<id>.jpg"). null en los mensajes de solo texto.
    private String imageUrl;

    // Constructor vacio para Hibernate.
    protected Message() {
    }

    public Message(UUID missionId, UUID senderId, String text) {
        this.missionId = missionId;
        this.senderId = senderId;
        this.text = text;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getMissionId() { return missionId; }
    public UUID getSenderId() { return senderId; }
    public String getText() { return text; }
    public Instant getCreatedAt() { return createdAt; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
