package com.fyp.furnituredriverapp.models;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;

public class DriverModel implements Serializable {

    @DocumentId
    private String docID;
    private String name, number, cnic, license, regNumber, cargoTypeID;
    private Long rating, rides;

    public DriverModel() {
    }

    public DriverModel(String name, String number, String cnic, String license, String regNumber, String cargoTypeID, Long rating, Long rides) {
        this.name = name;
        this.number = number;
        this.cnic = cnic;
        this.license = license;
        this.regNumber = regNumber;
        this.cargoTypeID = cargoTypeID;
        this.rating = rating;
        this.rides = rides;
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

    public Long getRating() {
        return rating;
    }

    public void setRating(Long rating) {
        this.rating = rating;
    }

    public Long getRides() {
        return rides;
    }

    public void setRides(Long rides) {
        this.rides = rides;
    }
}
