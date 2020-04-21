package com.fyp.furnituredriverapp.models;

import java.io.Serializable;

public class FurnitureModel implements Serializable {
    private String furnitureName, furnitureWidth, furnitureHeight, furnitureLength, furnitureWeight, furnitureQty, furnitureImage;
    private Boolean isAssemblyRequired;

    public FurnitureModel() {
    }

    public FurnitureModel(String furnitureName, String furnitureWidth, String furnitureHeight, String furnitureLength, String furnitureWeight, String furnitureQty, String furnitureImage, Boolean isAssemblyRequired) {
        this.furnitureName = furnitureName;
        this.furnitureWidth = furnitureWidth;
        this.furnitureHeight = furnitureHeight;
        this.furnitureLength = furnitureLength;
        this.furnitureWeight = furnitureWeight;
        this.furnitureQty = furnitureQty;
        this.furnitureImage = furnitureImage;
        this.isAssemblyRequired = isAssemblyRequired;
    }

    public String getFurnitureName() {
        return furnitureName;
    }

    public String getFurnitureWidth() {
        return furnitureWidth;
    }

    public String getFurnitureHeight() {
        return furnitureHeight;
    }

    public String getFurnitureLength() {
        return furnitureLength;
    }

    public String getFurnitureWeight() {
        return furnitureWeight;
    }

    public String getFurnitureQty() {
        return furnitureQty;
    }

    public String getFurnitureImage() {
        return furnitureImage;
    }

    public Boolean getAssemblyRequired() {
        return isAssemblyRequired;
    }
}
