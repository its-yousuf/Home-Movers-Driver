package com.fyp.furnituredriverapp.models;

import java.io.Serializable;
import java.util.List;

public class HistoryModel implements Serializable {
    private PickUpLocation pickUpLocation;
    private DropOffLocation dropOffLocation;
    private List<FurnitureModel> furnitureModelList;
    private CargoTypeModel cargoTypeModel;
    private UserModel userModel;
    private Long workersQty, floorsQty, totalFare, rating;
    private String requestDateTime;

    public HistoryModel() {
    }

    public HistoryModel(PickUpLocation pickUpLocation, DropOffLocation dropOffLocation, List<FurnitureModel> furnitureModelList, CargoTypeModel cargoTypeModel, UserModel userModel, Long workersQty, Long floorsQty, Long totalFare, String requestDateTime) {
        this.pickUpLocation = pickUpLocation;
        this.dropOffLocation = dropOffLocation;
        this.furnitureModelList = furnitureModelList;
        this.cargoTypeModel = cargoTypeModel;
        this.userModel = userModel;
        this.workersQty = workersQty;
        this.floorsQty = floorsQty;
        this.totalFare = totalFare;
        this.requestDateTime = requestDateTime;
    }

    public HistoryModel(PickUpLocation pickUpLocation, DropOffLocation dropOffLocation, List<FurnitureModel> furnitureModelList, CargoTypeModel cargoTypeModel, UserModel userModel, Long workersQty, Long floorsQty, Long totalFare, Long rating, String requestDateTime) {
        this.pickUpLocation = pickUpLocation;
        this.dropOffLocation = dropOffLocation;
        this.furnitureModelList = furnitureModelList;
        this.cargoTypeModel = cargoTypeModel;
        this.userModel = userModel;
        this.workersQty = workersQty;
        this.floorsQty = floorsQty;
        this.totalFare = totalFare;
        this.rating = rating;
        this.requestDateTime = requestDateTime;
    }

    public Long getRating() {
        return rating;
    }

    public PickUpLocation getPickUpLocation() {
        return pickUpLocation;
    }

    public DropOffLocation getDropOffLocation() {
        return dropOffLocation;
    }

    public List<FurnitureModel> getFurnitureModelList() {
        return furnitureModelList;
    }

    public CargoTypeModel getCargoTypeModel() {
        return cargoTypeModel;
    }

    public UserModel getUserModel() {
        return userModel;
    }

    public Long getWorkersQty() {
        return workersQty;
    }

    public Long getFloorsQty() {
        return floorsQty;
    }

    public Long getTotalFare() {
        return totalFare;
    }

    public String getRequestDateTime() {
        return requestDateTime;
    }
}
