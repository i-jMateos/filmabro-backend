package com.filmabro.backend.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.filmabro.backend.mission.MissionType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String displayName;

    // Email con el que se entra. "unique": no puede haber dos iguales.
    // No es nullable=false porque los usuarios de prueba antiguos no tienen.
    @Column(unique = true)
    private String email;

    // La contrasena NUNCA se guarda tal cual: se guarda su hash (BCrypt).
    // @JsonIgnore -> Jackson no la mete nunca en ninguna respuesta JSON.
    @JsonIgnore
    private String passwordHash;

    private String avatarUrl;

    @Column(nullable = false)
    private double rating = 0.0;

    @Column(nullable = false)
    private int missionsCompleted = 0;

    @Column(nullable = false)
    private int missionsRequested = 0;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalEarned = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean identityVerified = false;

    @ElementCollection
    @CollectionTable(name = "user_languages", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "language")
    private List<String> languages = new ArrayList<>();

    private String stripeConnectAccountId;

    @ElementCollection(targetClass = MissionType.class)
    @CollectionTable(name = "user_preferred_mission_types", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "mission_type")
    private Set<MissionType> preferredMissionTypes = new HashSet<>();

    // JPA necesita un constructor vacio para poder reconstruir el objeto
    // a partir de una fila de la base de datos. No lo usamos nosotros directamente.
    protected User() {
    }

    public User(String displayName) {
        this.displayName = displayName;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getMissionsCompleted() {
        return missionsCompleted;
    }

    public void setMissionsCompleted(int missionsCompleted) {
        this.missionsCompleted = missionsCompleted;
    }

    public int getMissionsRequested() {
        return missionsRequested;
    }

    public void setMissionsRequested(int missionsRequested) {
        this.missionsRequested = missionsRequested;
    }

    public BigDecimal getTotalEarned() {
        return totalEarned;
    }

    public void setTotalEarned(BigDecimal totalEarned) {
        this.totalEarned = totalEarned;
    }

    public boolean isIdentityVerified() {
        return identityVerified;
    }

    public void setIdentityVerified(boolean identityVerified) {
        this.identityVerified = identityVerified;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }

    public String getStripeConnectAccountId() {
        return stripeConnectAccountId;
    }

    public void setStripeConnectAccountId(String stripeConnectAccountId) {
        this.stripeConnectAccountId = stripeConnectAccountId;
    }

    public Set<MissionType> getPreferredMissionTypes() {
        return preferredMissionTypes;
    }

    public void setPreferredMissionTypes(Set<MissionType> preferredMissionTypes) {
        this.preferredMissionTypes = preferredMissionTypes;
    }
}
