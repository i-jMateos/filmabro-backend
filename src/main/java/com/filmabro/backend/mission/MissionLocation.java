package com.filmabro.backend.mission;

import jakarta.persistence.Embeddable;

@Embeddable
public class MissionLocation {

    private double latitude;
    private double longitude;
    private String label;

    protected MissionLocation() {
        // JPA necesita este constructor vacio, igual que en User.
    }

    public MissionLocation(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
