package com.fyp.furnituredriverapp.models;

import java.io.Serializable;

public class PickUpLocation implements Serializable {
    private Double latitude, longitude;

    public PickUpLocation() {
    }

    public PickUpLocation(Double latitude, Double longitude) {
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
