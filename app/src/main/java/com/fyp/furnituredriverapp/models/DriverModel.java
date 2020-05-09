package com.fyp.furnituredriverapp.models;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;

public class DriverModel implements Serializable {

    @DocumentId
    private String docID;
    private String name, number, cnic, license, regNumber, cargoTypeID;

    public DriverModel() {
    }

    public DriverModel(String name, String number, String cnic, String license, String regNumber, String cargoTypeID) {
        this.name = name;
        this.number = number;
        this.cnic = cnic;
        this.license = license;
        this.regNumber = regNumber;
        this.cargoTypeID = cargoTypeID;
    }

    public String getDocID() {
        return docID;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }

    public String getCnic() {
        return cnic;
    }

    public String getLicense() {
        return license;
    }

    public String getRegNumber() {
        return regNumber;
    }

    public String getCargoTypeID() {
        return cargoTypeID;
    }
}
