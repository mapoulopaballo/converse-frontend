package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class UserProfileResponse {

    @SerializedName("firstName")
    private String firstName;
    @SerializedName("lastName")
    private String lastName;

    public UserProfileResponse() {}

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
