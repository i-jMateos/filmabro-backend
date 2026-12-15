package com.filmabro.backend.mission;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "missions")
public class Mission {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID requesterId;

    // Nullable: al crearse la mision todavia no hay Bro asignado.
    private UUID broId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MissionType type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String missionDescription;

    @Embedded
    private MissionLocation location;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal reward;

    @Column(precision = 12, scale = 2)
    private BigDecimal productBudget;

    private Instant deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MissionUrgency urgency = MissionUrgency.NORMAL;

    @Embedded
    private MediaRequirements mediaRequirements = new MediaRequirements();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MissionStatus status = MissionStatus.PUBLISHED;

    private String referencePhotoUrl;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    // Hora limite para que el Bro cancele despues de aceptar. La pone quien
    // publica. Si es null, se puede cancelar en cualquier momento.
    private Instant cancelUntil;

    protected Mission() {
        // JPA necesita este constructor vacio, igual que en User.
    }

    public Mission(UUID requesterId, MissionType type, String title, String missionDescription,
                    MissionLocation location, BigDecimal reward) {
        this.requesterId = requesterId;
        this.type = type;
        this.title = title;
        this.missionDescription = missionDescription;
        this.location = location;
        this.reward = reward;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRequesterId() {
        return requesterId;
    }

    public UUID getBroId() {
        return broId;
    }

    public void setBroId(UUID broId) {
        this.broId = broId;
    }

    public MissionType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMissionDescription() {
        return missionDescription;
    }

    public void setMissionDescription(String missionDescription) {
        this.missionDescription = missionDescription;
    }

    public MissionLocation getLocation() {
        return location;
    }

    public void setLocation(MissionLocation location) {
        this.location = location;
    }

    public BigDecimal getReward() {
        return reward;
    }

    public void setReward(BigDecimal reward) {
        this.reward = reward;
    }

    public BigDecimal getProductBudget() {
        return productBudget;
    }

    public void setProductBudget(BigDecimal productBudget) {
        this.productBudget = productBudget;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public void setDeadline(Instant deadline) {
        this.deadline = deadline;
    }

    public MissionUrgency getUrgency() {
        return urgency;
    }

    public void setUrgency(MissionUrgency urgency) {
        this.urgency = urgency;
    }

    public MediaRequirements getMediaRequirements() {
        return mediaRequirements;
    }

    public void setMediaRequirements(MediaRequirements mediaRequirements) {
        this.mediaRequirements = mediaRequirements;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public void setStatus(MissionStatus status) {
        this.status = status;
    }

    public String getReferencePhotoUrl() {
        return referencePhotoUrl;
    }

    public void setReferencePhotoUrl(String referencePhotoUrl) {
        this.referencePhotoUrl = referencePhotoUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getCancelUntil() {
        return cancelUntil;
    }

    public void setCancelUntil(Instant cancelUntil) {
        this.cancelUntil = cancelUntil;
    }
}
