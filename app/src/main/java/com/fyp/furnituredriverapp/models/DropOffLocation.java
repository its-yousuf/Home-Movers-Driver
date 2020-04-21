package com.fyp.furnituredriverapp.models;

import java.io.Serializable;

public class DropOffLocation implements Serializable {
    private Double latitude, longitude;

    public DropOffLocation() {
    }

    public DropOffLocation(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}
