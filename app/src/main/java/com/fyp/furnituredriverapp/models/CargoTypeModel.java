package com.fyp.furnituredriverapp.models;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;

public class CargoTypeModel implements Serializable {
    @DocumentId
    private String cargoTypeID;
    private String cargoName, cargoIcon, cargoImage;
    private long cargoBasicFare, cargoKMFare, cargoMaxWeight;

    public CargoTypeModel() {
    }

    public CargoTypeModel(String cargoName, long cargoBasicFare, long cargoKMFare, long cargoMaxWeight, String cargoIcon, String cargoImage) {
        this.cargoName = cargoName;
        this.cargoBasicFare = cargoBasicFare;
        this.cargoKMFare = cargoKMFare;
        this.cargoMaxWeight = cargoMaxWeight;
        this.cargoIcon = cargoIcon;
        this.cargoImage = cargoImage;
    }

    public String getCargoTypeID() {
        return cargoTypeID;
    }

    public String getCargoName() {
        return cargoName;
    }

    public long getCargoBasicFare() {
        return cargoBasicFare;
    }

    public long getCargoKMFare() {
        return cargoKMFare;
    }

    public long getCargoMaxWeight() {
        return cargoMaxWeight;
    }

    public String getCargoIcon() {
        return cargoIcon;
    }

    public String getCargoImage() {
        return cargoImage;
    }
}
