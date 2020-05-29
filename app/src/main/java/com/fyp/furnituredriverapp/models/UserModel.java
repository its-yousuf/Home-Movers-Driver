package com.fyp.furnituredriverapp.models;

import com.google.firebase.firestore.DocumentId;

import java.io.Serializable;

public class UserModel implements Serializable {

    @DocumentId
    private String docID;
    private String name, number, email;
    private Long rating, rides;

    public UserModel() {
    }

    public UserModel(String name, String number, String email, Long rating, Long rides) {
        this.name = name;
        this.number = number;
        this.email = email;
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

    public String getEmail() {
        return email;
    }

    public Long getRating() {
        return rating;
    }

    public Long getRides() {
        return rides;
    }
}
