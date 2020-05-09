package com.fyp.furnituredriverapp.models;

import java.io.Serializable;

public class DriverLocation implements Serializable {
    private Double latitude, longitude;

    public DriverLocation() {
    }

    public DriverLocation(Double latitude, Double longitude) {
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
