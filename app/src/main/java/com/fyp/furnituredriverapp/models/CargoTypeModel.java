package com.fyp.furnituredriverapp.models;

import com.google.firebase.firestore.DocumentId;

public class CargoTypeModel  {
    @DocumentId
    private String cargoTypeID;
    private String cargoName;
    private long cargoBasicFare, cargoKMFare, cargoMaxWeight;

    public CargoTypeModel() {
    }

    public CargoTypeModel(String cargoName, long cargoBasicFare, long cargoKMFare, long cargoMaxWeight) {
        this.cargoName = cargoName;
        this.cargoBasicFare = cargoBasicFare;
        this.cargoKMFare = cargoKMFare;
        this.cargoMaxWeight = cargoMaxWeight;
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
}
