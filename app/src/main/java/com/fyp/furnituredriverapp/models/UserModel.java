package com.fyp.furnituredriverapp.models;

import java.io.Serializable;

public class UserModel implements Serializable {
    private String name, number, email;

    public UserModel() {
    }

    public UserModel(String name, String number, String email) {
        this.name = name;
        this.number = number;
        this.email = email;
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
}
