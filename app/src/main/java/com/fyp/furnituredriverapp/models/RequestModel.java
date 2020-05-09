package com.fyp.furnituredriverapp.models;

import com.google.firebase.database.IgnoreExtraProperties;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@IgnoreExtraProperties
public class RequestModel {
    public UserModel userModel;
    public PickUpLocation pickUpLocation;
    public DropOffLocation dropOffLocation;
    public List<FurnitureModel> furnitureModelList;
    public CargoTypeModel cargoTypeModel;
    public Long workersQty, floorsQty, totalFare;
    public String requestStatus, requestDateTime;

    public RequestModel() {
    }

    public RequestModel(UserModel userModel, PickUpLocation pickUpLocation, DropOffLocation dropOffLocation, List<FurnitureModel> furnitureModelList, CargoTypeModel cargoTypeModel, Long workersQty, Long floorsQty, Long totalFare, String requestStatus) {
        this.userModel = userModel;
        this.pickUpLocation = pickUpLocation;
        this.dropOffLocation = dropOffLocation;
        this.furnitureModelList = furnitureModelList;
        this.cargoTypeModel = cargoTypeModel;
        this.workersQty = workersQty;
        this.floorsQty = floorsQty;
        this.totalFare = totalFare;
        this.requestStatus = requestStatus;
        this.requestDateTime =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date())
                + ", " +
                new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

    }
}
