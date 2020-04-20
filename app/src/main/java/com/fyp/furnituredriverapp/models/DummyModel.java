package com.fyp.furnituredriverapp.models;

public class DummyModel {
    public String userName, userNumber, userEmail, requestStatus;
    public Double pickUpLat, pickUpLng, dropOffLat, dropOffLng;

    public DummyModel() {
    }

    public DummyModel(String userName, String userNumber, String userEmail, Double pickUpLat, Double pickUpLng, Double dropOffLat, Double dropOffLng, String requestStatus) {
        this.userName = userName;
        this.userNumber = userNumber;
        this.userEmail = userEmail;
        this.pickUpLat = pickUpLat;
        this.pickUpLng = pickUpLng;
        this.dropOffLat = dropOffLat;
        this.dropOffLng = dropOffLng;
        this.requestStatus = requestStatus;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserNumber() {
        return userNumber;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public Double getPickUpLat() {
        return pickUpLat;
    }

    public Double getPickUpLng() {
        return pickUpLng;
    }

    public Double getDropOffLat() {
        return dropOffLat;
    }

    public Double getDropOffLng() {
        return dropOffLng;
    }
}
